package demo;

import java.net.URI;
import java.util.*;
import featureflow.FeatureFlow;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

@SpringBootApplication
public class Store {
    public static void main(String[] args){
        var app=new SpringApplication(Store.class);
        app.setDefaultProperties(Map.of("server.port","8090","server.address","127.0.0.1"));
        app.run(args);
    }

    @Bean FeatureFlow client(){
        return new FeatureFlow(URI.create(System.getenv().getOrDefault("FEATUREFLOW_ORIGIN","http://127.0.0.1:8080")),System.getenv("FEATUREFLOW_SDK_KEY"));
    }
}

@RestController
class Checkout {
    private final FeatureFlow client;
    private final String key=System.getenv().getOrDefault("FEATUREFLOW_STORE_FLAG","quick-checkout");
    Checkout(FeatureFlow client){this.client=client;}
    record Order(String visitor,long version){}
    @PostMapping("/checkout")
    Map<String,Object> checkout(@RequestBody FeatureFlow.Subject subject){
        if(subject.id()==null||subject.id().isBlank())throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        var value=client.batch(List.of(key),subject,true).path(key);
        return Map.of("quick",value.path("value").asBoolean(false),"version",value.path("version").asLong(0),"online",client.healthy());
    }
    @PostMapping("/purchase")
    Map<String,Boolean> purchase(@RequestBody Order order){
        return Map.of("tracked",client.convert(key,order.version(),order.visitor(),"purchase"));
    }
}

