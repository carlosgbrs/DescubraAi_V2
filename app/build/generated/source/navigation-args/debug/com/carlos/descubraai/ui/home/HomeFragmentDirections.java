package com.carlos.descubraai.ui.home;

import androidx.annotation.NonNull;
import androidx.navigation.ActionOnlyNavDirections;
import androidx.navigation.NavDirections;
import com.carlos.descubraai.R;

public class HomeFragmentDirections {
  private HomeFragmentDirections() {
  }

  @NonNull
  public static NavDirections actionHomeToDetail() {
    return new ActionOnlyNavDirections(R.id.action_home_to_detail);
  }
}
