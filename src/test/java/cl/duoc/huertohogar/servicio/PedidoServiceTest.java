package cl.duoc.huertohogar.servicio;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

// Pruebas de la regla de envio.
class PedidoServiceTest {
    @Test
    void cobraEnvioBajoVeinteMil() {
        assertEquals(2000, PedidoService.calcularEnvio(19990));
    }

    @Test
    void envioGratisDesdeVeinteMil() {
        assertEquals(0, PedidoService.calcularEnvio(20000));
        assertEquals(0, PedidoService.calcularEnvio(35000));
    }
}
