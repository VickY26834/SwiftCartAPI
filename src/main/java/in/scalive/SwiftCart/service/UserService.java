package in.scalive.SwiftCart.service;

import java.util.List;

import in.scalive.SwiftCart.dto.request.UpdateUserRequestDTO;
import in.scalive.SwiftCart.dto.request.UserRequestDTO;
import in.scalive.SwiftCart.dto.response.UserResponseDTO;

public interface UserService {
      UserResponseDTO createUser(UserRequestDTO userRequest);
      UserResponseDTO getUserById(Long id);
      UserResponseDTO getUserByEmail(String email);
      List<UserResponseDTO> getAllUsers();
      List<UserResponseDTO> getActiveUsers();
      UserResponseDTO updateUser(Long id, UpdateUserRequestDTO userRequest);
      void activateUser(Long id);
      void deActivateUser(Long id);
      List<UserResponseDTO> searchUser(String keyword);
      boolean  existsByEmail(String email);
}
