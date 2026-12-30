package featureflow;

import com.sun.net.httpserver.HttpServer;
import java.net.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ClientTest {
    @Test void typedRetryAndRevocation() throws Exception {
        var server=HttpServer.create(new InetSocketAddress("127.0.0.1",0),0);
        var status=new AtomicInteger(200);
        var calls=new AtomicInteger();
        server.createContext("/api/sdk/batch",exchange->{
            calls.incrementAndGet();
            try(exchange){
                byte[] body="{\"checkout\":{\"value\":true,\"version\":2}}".getBytes(java.nio.charset.StandardCharsets.UTF_8);
                exchange.sendResponseHeaders(status.get(),body.length);
                exchange.getResponseBody().write(body);
            }
        });
        server.start();
        try(var client=new FeatureFlow(URI.create("http://127.0.0.1:"+server.getAddress().getPort()),UUID.randomUUID().toString())){
            var user=new FeatureFlow.Subject("shopper",Map.of());
            assertTrue(client.getBoolean("checkout",user,false));
            assertEquals("old",client.getString("checkout",user,"old"));
            assertTrue(client.healthy());
            status.set(503);
            assertTrue(client.getBoolean("checkout",user,false));
            assertEquals(5,calls.get());
            assertFalse(client.healthy());
            status.set(401);
            assertFalse(client.getBoolean("checkout",user,false));
        }finally{server.stop(0);}
    }
}
