package es.udc.psi_2025_26.FitSense.domain.detection;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.Assert.assertThrows;

import org.junit.Test;

// Tests de DetectorParams: umbral y tiempo mínimo entre repeticiones
// Se prueba que admite los parámetros adecuados y que lanza las excepciones cuando toca
public class DetectorParamsTest {

    @Test
    public void constructor_ParametrosValidos_LosGuarda() {
        DetectorParams params = new DetectorParams(2.5f, 1400);

        assertThat(params.threshold).isEqualTo(2.5f);
        assertThat(params.minIntervalMs).isEqualTo(1400L);
    }

    @Test
    public void constructor_IntervaloCero_EsValido() {
        assertThat(new DetectorParams(1f, 0).minIntervalMs).isEqualTo(0L);
    }

    @Test
    public void constructor_UmbralCero_LanzaIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> new DetectorParams(0f, 500));
    }

    @Test
    public void constructor_UmbralNegativo_LanzaIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> new DetectorParams(-1f, 500));
    }

    @Test
    public void constructor_IntervaloNegativo_LanzaIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> new DetectorParams(3f, -1));
    }

    @Test
    public void equals_MismosValores_SonIgualesYConElMismoHash() {
        DetectorParams a = new DetectorParams(3f, 600);
        DetectorParams b = new DetectorParams(3f, 600);

        assertThat(a).isEqualTo(b);
        assertThat(a.hashCode()).isEqualTo(b.hashCode());
    }

    @Test
    public void equals_DistintoUmbral_NoSonIguales() {
        assertThat(new DetectorParams(3f, 600)).isNotEqualTo(new DetectorParams(3.5f, 600));
    }
}
