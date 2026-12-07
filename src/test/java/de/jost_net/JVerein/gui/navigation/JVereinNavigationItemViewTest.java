package de.jost_net.JVerein.gui.navigation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;

import org.junit.jupiter.api.Test;

import de.jost_net.JVerein.gui.action.LesefelddefinitionenAction;
import de.jost_net.JVerein.gui.action.StartViewAction;
import de.jost_net.JVerein.gui.view.LesefeldListeView;
import de.jost_net.JVerein.gui.view.MitgliedListeView;

class JVereinNavigationItemViewTest
{
  @Test
  void exposesTheViewOfAStartAction()
  {
    JVereinNavigationItem item = new JVereinNavigationItem(null, "Mitglieder",
        new StartViewAction(MitgliedListeView.class));
    assertEquals(MitgliedListeView.class.getName(), item.getAttribute("view"));
    assertTrue(Arrays.asList(item.getAttributeNames()).contains("view"));
  }

  @Test
  void exposesTheViewOfTheLesefelderAction()
  {
    JVereinNavigationItem item = new JVereinNavigationItem(null, "Lesefelder",
        new LesefelddefinitionenAction(null));
    assertEquals(LesefeldListeView.class.getName(), item.getAttribute("view"));
  }

  @Test
  void foldersHaveNoView()
  {
    JVereinNavigationItem item = new JVereinNavigationItem(null, "Ordner", null);
    assertNull(item.getAttribute("view"));
    assertEquals("Ordner", item.getAttribute("name"));
  }
}
