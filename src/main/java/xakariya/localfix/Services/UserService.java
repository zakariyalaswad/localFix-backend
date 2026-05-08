package xakariya.localfix.Services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import xakariya.localfix.Entity.User;
import xakariya.localfix.Repositories.UserRepository;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    public User addUser(User user){
        String encodedPassword = passwordEncoder.encode(user.getPassword());
        user.setPassword(encodedPassword);
        return userRepository.save(user);
    }
    public User findByEmail(String email){
        return userRepository.findByEmail(email);
    }
    public List<User> findAll(){
        return userRepository.findAll();
    }

    public void DeleteUserByEmail(String email){
        User user=userRepository.findByEmail(email);
        userRepository.delete(user);
    }
    public User UpdateUserById(Long id ,User user){
        User userUpdated=this.getUserById(id);
        userUpdated.setPhone(user.getPhone());
        userUpdated.setFullName(user.getFullName());
        userUpdated.setUpdatedAt(LocalDateTime.now());
        return userRepository.save(userUpdated);
    }

    public boolean existsByEmail(String email){
        return userRepository.existsByEmail(email);
    }
    public boolean existsById(Long id){
        return userRepository.existsById(id);
    }

    public User getUserById(Long id){
        return userRepository.findById(id).orElseThrow(()->new RuntimeException("User Not Found"));
    }


}
