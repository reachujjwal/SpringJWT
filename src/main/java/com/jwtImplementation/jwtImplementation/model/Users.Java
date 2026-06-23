
import jakarta.persistence.Entity;
import lombok.Data;

@Entity
@Data
public class Users{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private String username;
    
    private String password;

    private String role;
}