package de.shalorian.chummer.view.tab;

/**
 * Bedienzustand des Status-Panels, der Neuaufbauten überdauert: ob die Karten Fahrzeug- und Drohnenzustand aufgeklappt
 * sind. Hält der Charakterbogen; nicht gespeichert.
 */
public final class StatusPanelState {

  private boolean vehiclesExpanded = true;
  private boolean dronesExpanded = true;

  boolean isExpanded(boolean drones) {
    return drones ? dronesExpanded : vehiclesExpanded;
  }

  void setExpanded(boolean drones, boolean expanded) {
    if (drones) {
      dronesExpanded = expanded;
    } else {
      vehiclesExpanded = expanded;
    }
  }
}
