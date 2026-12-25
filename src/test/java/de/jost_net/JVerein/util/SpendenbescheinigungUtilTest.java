package de.jost_net.JVerein.util;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.util.Base64;

import javax.imageio.ImageIO;

import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import com.itextpdf.text.Image;

import de.jost_net.JVerein.Einstellungen;
import de.jost_net.JVerein.Einstellungen.Property;
import de.jost_net.JVerein.rmi.Spendenbescheinigung;
import de.willuhn.util.ApplicationException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class SpendenbescheinigungUtilTest
{
  @Test
  void getUnterschriftImageSkaliertAufGemeinsameMaximalgroesse()
      throws Exception
  {
    BufferedImage source = new BufferedImage(624, 158,
        BufferedImage.TYPE_INT_RGB);
    ByteArrayOutputStream bytes = new ByteArrayOutputStream();
    ImageIO.write(source, "png", bytes);

    Spendenbescheinigung spb = mock(Spendenbescheinigung.class);
    when(spb.isEchteGeldspende()).thenReturn(true);

    try (MockedStatic<Einstellungen> einstellungen = Mockito
        .mockStatic(Einstellungen.class))
    {
      einstellungen
          .when(() -> Einstellungen.getEinstellung(Property.UNTERSCHRIFTDRUCKEN))
          .thenReturn(Boolean.TRUE);
      einstellungen
          .when(() -> Einstellungen.getEinstellung(Property.UNTERSCHRIFT))
          .thenReturn(Base64.getEncoder().encodeToString(bytes.toByteArray()));

      Image signature = SpendenbescheinigungUtil.getUnterschriftImage(true);
      Image donationSignature = SpendenbescheinigungUtil
          .getUnterschriftImage(spb);

      assertNotNull(signature);
      assertNotNull(donationSignature);
      assertTrue(signature.getScaledWidth() <= 400);
      assertTrue(signature.getScaledHeight() <= 55);
      assertTrue(donationSignature.getScaledWidth() <= 400);
      assertTrue(donationSignature.getScaledHeight() <= 55);
    }
  }

  @Test
  void validateUnterschriftMeldetFehlendesBild()
  {
    try (MockedStatic<Einstellungen> einstellungen = Mockito
        .mockStatic(Einstellungen.class))
    {
      einstellungen
          .when(() -> Einstellungen.getEinstellung(Property.UNTERSCHRIFTDRUCKEN))
          .thenReturn(Boolean.TRUE);
      einstellungen
          .when(() -> Einstellungen.getEinstellung(Property.UNTERSCHRIFT))
          .thenReturn("");

      ApplicationException exception = assertThrows(ApplicationException.class,
          () -> SpendenbescheinigungUtil.validateUnterschrift(true));
      assertEquals(SpendenbescheinigungUtil.UNTERSCHRIFT_FEHLT,
          exception.getMessage());
    }
  }
}
