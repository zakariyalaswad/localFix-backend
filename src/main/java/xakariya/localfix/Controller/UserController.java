package xakariya.localfix.Controller;


import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import xakariya.localfix.Entity.User;
import xakariya.localfix.Services.UserService;

@RestController
@RequestMapping("/api/auth")
public class UserController {
    private UserService service;
    public UserController(UserService service) {
        this.service=service;
    }

    @PostMapping("/addUser")
    public ResponseEntity<?> addUser(@RequestBody User user) {
        try{
            User userAdded=this.service.addUser(user);
            return ResponseEntity.status(201).body(userAdded);
        }catch(DataIntegrityViolationException ex){
            return ResponseEntity.badRequest().body(ex.getMessage());
        }
    }

    @DeleteMapping("/deleteUser/{email}")
    public ResponseEntity<?> deleteUser(@PathVariable String email) {

        if(service.existsByEmail(email)){
            service.DeleteUserByEmail(email);
            return ResponseEntity.status(200).body("User deleted successfully");
        }
        return ResponseEntity.status(404).body("User not found");

    }

    @PutMapping("/updateUser/{id}")
    public ResponseEntity<?> updateUser(@PathVariable Long id ,@RequestBody User user) {
        if(service.existsById(id)) {
            User userUpdated = service.UpdateUserById(id, user);
            return ResponseEntity.ok().body(userUpdated);
        }
        return ResponseEntity.status(404).body("User not found");
    }
}
