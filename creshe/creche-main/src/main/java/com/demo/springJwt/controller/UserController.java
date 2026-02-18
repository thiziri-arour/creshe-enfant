package com.demo.springJwt.controller;


import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.demo.springJwt.model.AddUserDto;
import com.demo.springJwt.model.AuthenticationResponse;
import com.demo.springJwt.model.Role;
import com.demo.springJwt.model.UserApp;
import com.demo.springJwt.model.UserDto;
import com.demo.springJwt.repository.UserRepository;


// import com.example.preinscriptioncreche.service.UserService;

@RestController
@RequestMapping("/users")
@CrossOrigin("http://localhost:3000")
public class UserController {
    
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private PasswordEncoder encoder;


    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/adduser")
public ResponseEntity<String> newUser (@RequestBody AddUserDto newUserDto){
    UserApp newUser = new UserApp();
    newUser.setFirstName(newUserDto.getFirstName());
    newUser.setLastName(newUserDto.getLastName());
    newUser.setUsername(newUserDto.getUsername());
    newUser.setAdress(newUserDto.getAdress());
    newUser.setBirth(newUserDto.getBirth());
    newUser.setPhoneNum(newUserDto.getPhoneNum());
    newUser.setPassword(encoder.encode(newUserDto.getPassword()));
    newUser.setEmail(newUserDto.getEmail());
    newUser.setRole(Role.valueOf(newUserDto.getRole()));
    userRepository.save(newUser);
    return ResponseEntity.ok("User added Succffly");
}

// @PreAuthorize("hasRole('ADMIN')")
// @GetMapping("/getUser/{idU}")
// public ResponseEntity<?> getUser(@PathVariable Long idU) {
//     UserApp user = userRepository.findById(idU).orElse(null);
//     if (user == null) {
//         return ResponseEntity.notFound().build();
//     }
//     UserDto userDto = new UserDto();
//     userDto.setIdU(user.getIdU());
//     userDto.setFirstName(user.getFirstName());
//     userDto.setLastName(user.getLastName());
//     userDto.setUsername(user.getUsername());
//     userDto.setPassword(user.getPassword());
//     userDto.setBirth(user.getBirthdate());
//     userDto.setEmail(user.getEmail());
//     userDto.setAdress(user.getAdress());
//     userDto.setPhoneNum(user.getPhoneNum());
//     userDto.setImage(user.getImage());
//     userDto.setRole(user.getRole());
//     return ResponseEntity.ok(userDto);
// }


@PreAuthorize("hasRole('ADMIN')")
@GetMapping("/getUsers")
public List<UserDto> getUsers() {
  List<UserApp> users = userRepository.findAll();
  List<UserDto> userDtos = new ArrayList<>();
  for (UserApp user : users) {
    UserDto userDto = new UserDto();
    userDto.setIdU(user.getIdU());
    userDto.setFirstName(user.getFirstName());
    userDto.setLastName(user.getLastName());
    userDto.setUsername(user.getUsername());
    userDto.setPassword(user.getPassword());
    userDto.setEmail(user.getEmail());
   userDto.setBirth(user.getBirth());
    userDto.setAdress(user.getAdress());
    userDto.setPhoneNum(user.getPhoneNum());
    userDto.setImage(user.getImage());
    userDto.setRole(user.getRole());
    userDtos.add(userDto);
  }
  return userDtos;
}

@PreAuthorize("hasRole('ADMIN')")
@GetMapping("/getUser/{idU}")
public ResponseEntity<?> getUser(@PathVariable Long idU) {
    UserApp user = userRepository.findById(idU).orElse(null);
    if (user == null) {
        return ResponseEntity.notFound().build();
    }
    UserDto userDto = new UserDto();
    userDto.setIdU(user.getIdU());
    userDto.setFirstName(user.getFirstName());
    userDto.setLastName(user.getLastName());
    userDto.setUsername(user.getUsername());
    userDto.setPassword(user.getPassword());
    userDto.setBirth(user.getBirth());
    userDto.setEmail(user.getEmail());
    userDto.setAdress(user.getAdress());
    userDto.setPhoneNum(user.getPhoneNum());
    userDto.setImage(user.getImage());
    userDto.setRole(user.getRole());
    return ResponseEntity.ok(userDto);
}



@PreAuthorize("hasRole('ADMIN')")
@PutMapping("/update/{idU}")
public ResponseEntity<?> updateUser(@PathVariable Long idU, @RequestBody UserDto userDto) {
    UserApp existingUser = userRepository.findById(idU).orElse(null);
    if (existingUser == null) {
        return ResponseEntity.notFound().build();
    }
    existingUser.setFirstName(userDto.getFirstName());
    existingUser.setLastName(userDto.getLastName());
    existingUser.setUsername(userDto.getUsername());
    existingUser.setPassword(encoder.encode(userDto.getPassword()));
    existingUser.setBirth(userDto.getBirth());
    existingUser.setEmail(userDto.getEmail());
    existingUser.setAdress(userDto.getAdress());
    existingUser.setPhoneNum(userDto.getPhoneNum());
    existingUser.setImage(userDto.getImage());
    existingUser.setRole(userDto.getRole());
    UserApp updatedUser = userRepository.save(existingUser);
    UserDto updatedUserDto = new UserDto();
    updatedUserDto.setIdU(updatedUser.getIdU());
    updatedUserDto.setFirstName(updatedUser.getFirstName());
    updatedUserDto.setLastName(updatedUser.getLastName());
    updatedUserDto.setUsername(updatedUser.getUsername());
    updatedUserDto.setPassword(updatedUser.getPassword());
    updatedUserDto.setBirth(updatedUser.getBirth());
    updatedUserDto.setEmail(updatedUser.getEmail());
    updatedUserDto.setAdress(updatedUser.getAdress());
    updatedUserDto.setPhoneNum(updatedUser.getPhoneNum());
    updatedUserDto.setImage(updatedUser.getImage());
    updatedUserDto.setRole(updatedUser.getRole());
    return ResponseEntity.ok(updatedUserDto);
}
//    @PreAuthorize("hasRole('ADMIN')")
@DeleteMapping("/delete/{idU}")
public String deleteUser(@PathVariable long idU) {
    try {
        userRepository.deleteById(idU);
        return "success";
    } catch (Exception e) {
        // Handle exception appropriately (e.g., log error, return specific error message)
        return "Error deleting user";
    }
}




// @GetMapping
//     public UserApp getCurrentUser() {
//         AuthenticationResponse authentication = SecurityContextHolder.getContext().getAuthentication();
//         return (UserApp) authentication.getPrincipal();
//     }


}