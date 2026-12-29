
package com.example.online_examination.service;

import com.example.online_examination.entity.User;

public interface UserService {

    User registerStudent(User user);

    User registerAdmin(User user);

    User loginUser(String email, String password);
}
