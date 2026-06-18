package org.example.service;

import lombok.AllArgsConstructor;
import lombok.Data;
import org.example.entities.UserInfo;
import org.example.eventProducer.UserInfoEvent;
import org.example.eventProducer.UserInfoProducer;
import org.example.model.UserInfoDto;
import org.example.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Objects;
import java.util.UUID;

@Component
@AllArgsConstructor
@Data
public class UserDetailsServiceImpl implements UserDetailsService {

    @Autowired
    private final UserRepository userRepository;

    @Autowired
    private final PasswordEncoder passwordEncoder;

    @Autowired
    private final UserInfoProducer userInfoProducer;
@Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
      UserInfo user = userRepository.findByUsername(username);
      if(user==null){
          throw new UsernameNotFoundException("could not found user..!!");
      }
      // when we get the user we set its role and get the username and password
      return new CustomUserDetails(user);
    }

    public UserInfo checkIfUserAlreadyExists(UserInfoDto userInfoDto){
         return userRepository.findByUsername(userInfoDto.getUsername());
    }

    // signup
    public Boolean signupUser(UserInfoDto userInfoDto){
    // this encrypts the password
    userInfoDto.setPassword(passwordEncoder.encode(userInfoDto.getPassword()));
    if(Objects.nonNull(checkIfUserAlreadyExists(userInfoDto))){
        return false;
    }
    String userId = UUID.randomUUID().toString();
    userRepository.save(new UserInfo(userId,userInfoDto.getUsername(),userInfoDto.getPassword(),new HashSet<>()));
//  userRepository.save(UserInfo.builder()
//             .userId(userId)
//             .username(userInfoDto.getUsername())
//             .password(userInfoDto.getPassword())
//             .build());
        userInfoProducer.sendEventTokafka(userInfoEventToPublish(userInfoDto,userId));

    return true;
    }
    public UserInfoEvent userInfoEventToPublish(UserInfoDto userInfoDto, String userId){
    return UserInfoEvent.builder().userId(userId).
            email(userInfoDto.getEmail()).
            firstName(userInfoDto.getFirstName()).
            lastName(userInfoDto.getLastName()).
            phoneNumber(userInfoDto.getPhoneNumber()).build();
    }
}

