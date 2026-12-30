package featureflow;

import com.sun.net.httpserver.HttpServer;
import java.net.*;
import java.nio.file.*;
import java.time.Duration;
import java.util.UUID;
import java.util.concurrent.atomic.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class OfflineTest {
    @Test void orderedRulesAndPrerequisites() throws Exception {
        var body=Files.readAllBytes(Path.of(System.getProperty("basedir","."),"../context.json"));
        var server=HttpServer.create(new InetSocketAddress("127.0.0.1",0),0);
        server.createContext("/api/sdk/snapshot",exchange->{
            try(exchange){exchange.sendResponseHeaders(200,body.length);exchange.getResponseBody().write(body);}
        });
        server.start();
        var url=URI.create("http://127.0.0.1:"+server.getAddress().getPort());
        try(var client=new Offline(url,"SERVER_"+UUID.randomUUID(),Duration.ofMinutes(1),Duration.ofMillis(500))){
            assertTrue(client.refresh());
            var attrs=java.util.Map.of("country","IN","version","1.10.0","email","x@example.test","value","2.01");
            assertTrue(client.get("gate","id",attrs,Boolean.class,false));
            assertEquals("early",client.get("label","id",attrs,String.class,"default"));
            assertEquals("later",client.get("label","id",java.util.Map.of("country","IN"),String.class,"default"));
            assertEquals("closed",client.get("label","id",String.class,"default"));
            assertEquals(3,client.get("price","id",attrs,Number.class,-1).intValue());
            assertEquals("mint",client.get("layout","id",attrs,java.util.Map.class,java.util.Map.of()).get("theme"));
            Thread.sleep(510);
            assertEquals("default",client.get("label","id",attrs,String.class,"default"));
        }finally{server.stop(0);}
    }
    @Test void recovery() throws Exception {
        var server=HttpServer.create(new InetSocketAddress("127.0.0.1",0),0);
        var status=new AtomicInteger(200);
        var sample=Files.readString(Path.of(System.getProperty("basedir","."),"../golden.json"));
        var body=new AtomicReference<>(sample);
        server.createContext("/api/sdk/snapshot",exchange->{
            try(exchange){
                var bytes=body.get().getBytes(java.nio.charset.StandardCharsets.UTF_8);
                exchange.sendResponseHeaders(status.get(),bytes.length);
                exchange.getResponseBody().write(bytes);
            }
        });
        server.start();
        var url=URI.create("http://127.0.0.1:"+server.getAddress().getPort());
        try(var client=new Offline(url,"SERVER_"+UUID.randomUUID(),Duration.ofMinutes(1))){
            assertEquals(8668,Offline.bucket("shop","dev","checkout","v1","उदय"));
            assertTrue(client.refresh());
            status.set(503);
            assertFalse(client.refresh());
            assertTrue(client.get("checkout","उदय",Boolean.class,false));
            assertEquals("classic",client.get("control","a",String.class,""));
            assertEquals("wrong",client.get("checkout","a",String.class,"wrong"));
            status.set(200);
            body.set(sample.replace("revision\":2","revision\":1"));
            assertFalse(client.refresh());
            body.set(sample.replace("revision\":2","revision\":3").replaceFirst("version\":1","version\":2").replace("8669","8668"));
            assertTrue(client.refresh());
            assertFalse(client.get("checkout","उदय",Boolean.class,true));
            status.set(401);
            assertFalse(client.refresh());
            assertEquals("empty",client.get("control","a",String.class,"empty"));
        }finally{server.stop(0);}
    }
}
