package com.carlos.descubraai.ui.map;

import android.app.AlertDialog;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.drawable.Drawable;
import android.location.Address;
import android.location.Geocoder;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.content.res.AppCompatResources;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.carlos.descubraai.R;
import com.carlos.descubraai.model.Event;
import com.carlos.descubraai.viewmodel.HomeViewModel;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptor;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MapFragment extends Fragment implements OnMapReadyCallback {
    private GoogleMap map;
    private HomeViewModel vm;

    // marcador temporário ao tocar no mapa
    private Marker tempMarker;

    // marcadores persistentes dos eventos
    private final List<Marker> eventMarkers = new ArrayList<>();
    private List<Event> pendingEvents; // se os eventos chegarem antes do mapa

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_map, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(v, savedInstanceState);
        vm = new ViewModelProvider(requireActivity()).get(HomeViewModel.class);

        // Observa a lista de eventos e desenha os pins
        vm.getEvents().observe(getViewLifecycleOwner(), list -> {
            if (map == null) {
                pendingEvents = list;
                return;
            }
            renderEventMarkers(list);
        });

        SupportMapFragment mapFragment = (SupportMapFragment) getChildFragmentManager().findFragmentById(R.id.map);
        if (mapFragment != null) mapFragment.getMapAsync(this);
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        this.map = googleMap;

        // posição inicial (exemplo)
        LatLng sc = new LatLng(-27.1783, -51.5046);
        map.moveCamera(CameraUpdateFactory.newLatLngZoom(sc, 12f));

        // Se os eventos já tinham chegado, desenha agora
        if (pendingEvents != null) {
            renderEventMarkers(pendingEvents);
        }

        // Clique no mapa: mostra pin temporário e abre diálogo de cadastro
        map.setOnMapClickListener(latLng -> {
            if (tempMarker != null) tempMarker.remove();
            tempMarker = map.addMarker(
                    new MarkerOptions()
                            .position(latLng)
                            .title("Novo evento")
                            .icon(getPinIcon())
            );
            showCreateDialog(latLng);
        });
    }

    private void showCreateDialog(LatLng latLng) {
        LinearLayout layout = new LinearLayout(requireContext());
        layout.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (8 * getResources().getDisplayMetrics().density);
        layout.setPadding(pad, pad, pad, pad);

        EditText etName = new EditText(requireContext()); etName.setHint("Nome do evento");
        EditText etDate = new EditText(requireContext()); etDate.setHint("Data e hora");
        EditText etLoc  = new EditText(requireContext()); etLoc.setHint("Endereço/Local");

        layout.addView(etName);
        layout.addView(etDate);
        layout.addView(etLoc);

        // Preenche o endereço automaticamente (reverse geocoding)
        new Thread(() -> {
            String addr = getAddressString(latLng.latitude, latLng.longitude);
            if (addr != null && !addr.isEmpty()) {
                requireActivity().runOnUiThread(() -> etLoc.setText(addr));
            }
        }).start();

        new AlertDialog.Builder(requireContext())
                .setTitle("Cadastrar evento aqui?")
                .setView(layout)
                .setPositiveButton("Salvar", (d, w) -> {
                    String name = etName.getText().toString().trim();
                    String date = etDate.getText().toString().trim();
                    String loc  = etLoc.getText().toString().trim();
                    if (!name.isEmpty()) {
                        // salva no repositório (com coordenadas) e recarrega eventos
                        vm.addEventFromMap(name, date, loc, latLng.latitude, latLng.longitude);
                        // O observer acima chamará renderEventMarkers() assim que a lista atualizar
                    }
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    /** Desenha pins persistentes para cada evento com lat/lng */
    private void renderEventMarkers(List<Event> list) {
        // limpa marcadores antigos
        for (Marker m : eventMarkers) {
            if (m != null) m.remove();
        }
        eventMarkers.clear();

        if (list == null || map == null) return;

        for (Event e : list) {
            if (e.lat != null && e.lng != null) {
                Marker m = map.addMarker(new MarkerOptions()
                        .position(new LatLng(e.lat, e.lng))
                        .title(e.name != null ? e.name : "Evento")
                        .snippet(e.location != null ? e.location : "")
                        .icon(getPinIcon()));
                eventMarkers.add(m);
            }
        }
    }

    /** Converte o vetor ic_event_pin em BitmapDescriptor para usar como ícone */
    private BitmapDescriptor getPinIcon() {
        Drawable d = AppCompatResources.getDrawable(requireContext(), R.drawable.ic_event_pin);
        if (d == null) return BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_VIOLET);
        int w = d.getIntrinsicWidth() > 0 ? d.getIntrinsicWidth() : 72;
        int h = d.getIntrinsicHeight() > 0 ? d.getIntrinsicHeight() : 72;
        Bitmap b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(b);
        d.setBounds(0, 0, w, h);
        d.draw(c);
        return BitmapDescriptorFactory.fromBitmap(b);
    }

    /** Reverse geocoding simples para montar uma string de endereço */
    private String getAddressString(double lat, double lng) {
        try {
            Geocoder geocoder = new Geocoder(requireContext(), Locale.getDefault());
            List<Address> list = geocoder.getFromLocation(lat, lng, 1);
            if (list != null && !list.isEmpty()) {
                Address a = list.get(0);
                String thoroughfare = a.getThoroughfare(); // rua
                String sub = a.getSubThoroughfare();      // número
                String neighborhood = a.getSubLocality();
                String city = a.getLocality();
                StringBuilder sb = new StringBuilder();
                if (thoroughfare != null) sb.append(thoroughfare);
                if (sub != null) sb.append(", ").append(sub);
                if (neighborhood != null) sb.append(" - ").append(neighborhood);
                if (city != null) sb.append(" • ").append(city);
                String full = sb.toString().trim();
                if (full.isEmpty() && a.getAddressLine(0) != null) return a.getAddressLine(0);
                return full;
            }
        } catch (Exception ignored) {}
        return null;
    }
}
