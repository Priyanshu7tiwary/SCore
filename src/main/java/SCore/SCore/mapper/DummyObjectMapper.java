package SCore.SCore.mapper;

// Dummy ObjectMapper class for placeholder functionality
public class DummyObjectMapper {
    public DummyObjectMapper() {
        // Dummy constructor - does nothing for now
    }
    
    // Placeholder methods - can be implemented later if needed
    public String writeValueAsString(Object obj) {
        return obj.toString(); // Dummy implementation
    }
    
    public <T> T readValue(String content, Class<T> valueType) {
        return null; // Dummy implementation
    }
}
