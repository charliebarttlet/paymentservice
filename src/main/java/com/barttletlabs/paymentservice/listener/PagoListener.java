package com.barttletlabs.paymentservice.listener;


import com.barttletlabs.paymentservice.dto.PedidoEvent;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class PagoListener {

    // Se define la Queue que se va a escuchar
    @RabbitListener(queues = "pagos.queue")
    public void recibirPedido(PedidoEvent pedido) {
        System.out.println("==================================================");
        System.out.println("💳 [PagoListener] ¡Mensaje recibido desde AWS!");
        System.out.println("   -> ID del Pedido: " + pedido.getId());
        System.out.println("   -> Cliente: " + pedido.getNombreCliente());
        System.out.println("   -> Pizza a preparar: " + pedido.getPizza());
        System.out.println("   -> Total a cobrar: $" + pedido.getPrecio());
        System.out.println("==================================================");
    }
}

