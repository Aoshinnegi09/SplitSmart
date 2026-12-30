package flow;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class HookTest {
    @Test void restrictDestinations(){
        for(var url:new String[]{"http://8.8.8.8","https://localhost","https://127.0.0.1","https://[::1]",
            "https://169.254.169.254/latest","https://172.31.0.2","https://8.8.8.8@192.168.1.1",
            "https://100.64.0.1","https://10.1.1.1","https://8.8.8.8:8000","https://8.8.8.8/?x=1"})
            assertFalse(Hooks.allowed(url));
        assertTrue(Hooks.allowed("https://8.8.8.8/events"));
    }
}
