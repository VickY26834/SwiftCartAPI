package in.scalive.SwiftCart.service.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import in.scalive.SwiftCart.dto.request.UpdateUserRequestDTO;
import in.scalive.SwiftCart.dto.request.UserRequestDTO;
import in.scalive.SwiftCart.dto.response.UserResponseDTO;
import in.scalive.SwiftCart.entity.Cart;
import in.scalive.SwiftCart.entity.CartItem;
import in.scalive.SwiftCart.entity.User;
import in.scalive.SwiftCart.exception.DuplicateResourceException;
import in.scalive.SwiftCart.exception.ResourceNotFoundException;
import in.scalive.SwiftCart.repository.UserRepository;
import in.scalive.SwiftCart.service.UserService;

@Service
@Transactional
public class UserServiceImpl implements UserService {

	private UserRepository userRepo;

	@Autowired
	public UserServiceImpl(UserRepository userRepo) {
		this.userRepo = userRepo;
	}

	// mapping user to userResponseDTO
	private UserResponseDTO mapToResponseDTO(User user) {
		return UserResponseDTO.builder().id(user.getId()).fullName(user.getFullName()).email(user.getEmail())
				.phone(user.getPhone()).address(user.getAddress()).isActive(user.getIsActive()).build();
	}

	private User findUserById(Long id) {
		Optional<User> opt = userRepo.findById(id);
		if (opt.isPresent()) {
			return opt.get();
		}
		throw new ResourceNotFoundException("User", "id", id);
	}

	@Override
	public UserResponseDTO createUser(UserRequestDTO userRequest) {
		if (existsByEmail(userRequest.getEmail())) {
			throw new DuplicateResourceException("user", "email", userRequest.getEmail());
		}
		User user = User.builder().fullName(userRequest.getFullName()).email(userRequest.getEmail())
				.password(userRequest.getPassword()).phone(userRequest.getPhone()).address(userRequest.getAddress())
				.build();
		Cart cart = Cart.builder().user(user).build();
		user.setCart(cart);
		User savedUser = userRepo.save(user);
		return mapToResponseDTO(savedUser);
	}

	@Override
	public UserResponseDTO getUserById(Long id) {
		User user = findUserById(id);
		return mapToResponseDTO(user);
	}

	@Override
	public UserResponseDTO getUserByEmail(String email) {
		Optional<User> opt = userRepo.findByEmail(email);
		if (opt.isPresent()) {
			return mapToResponseDTO(opt.get());
		}
		throw new ResourceNotFoundException("user", "email", email);
	}

	@Override
	public List<UserResponseDTO> getAllUsers() {
		List<User> users = userRepo.findAll();
		List<UserResponseDTO> responseList = new ArrayList<>();
		for (User user : users) {
			responseList.add(mapToResponseDTO(user));
		}
		return responseList;
	}

	@Override
	public List<UserResponseDTO> getActiveUsers() {
		List<User> users = userRepo.findByIsActiveTrue();
		List<UserResponseDTO> responseList = new ArrayList<>();
		for (User user : users) {
			responseList.add(mapToResponseDTO(user));
		}
		return responseList;

	}

	@Override
	public UserResponseDTO updateUser(Long id, UpdateUserRequestDTO userRequest) {
		User user = findUserById(id);
		if (userRequest.getFullName() == null && userRequest.getPassword() == null && userRequest.getPhone() == null
				&& userRequest.getEmail() == null && userRequest.getAddress() == null) {
			throw new IllegalArgumentException("At least one field must be provided for updation");
		}
		if (user.getFullName() != null) {
			if (userRequest.getFullName().isBlank()) {
				throw new IllegalArgumentException("FullName cannot be blank");
			}
			user.setFullName(userRequest.getFullName());
		}
		if (user.getPassword() != null) {
			if (userRequest.getPassword().isBlank()) {
				throw new IllegalArgumentException("Password cannot be blank");
			}
			user.setPassword(userRequest.getPassword());
		}
		if (user.getPhone() != null) {
			if (userRequest.getPhone().isBlank()) {
				throw new IllegalArgumentException("Phone cannot be blank");
			}
			user.setPhone(userRequest.getPhone());
		}
		if (user.getEmail() != null) {
			if (userRequest.getEmail().isBlank()) {
				throw new IllegalArgumentException("Email cannot be blank");
			}
			if(userRepo.existsByEmail(userRequest.getEmail())) {
				throw new DuplicateResourceException("user","email",userRequest.getEmail());
			}
			user.setEmail(userRequest.getEmail());
		}
		if (user.getAddress() != null) {
			if (userRequest.getAddress().isBlank()) {
				throw new IllegalArgumentException("Address cannot be blank");
			}
			user.setAddress(userRequest.getAddress());
		}
		
		User updatedUser=userRepo.save(user);
		return mapToResponseDTO(updatedUser);
	}

	@Override
	public void activateUser(Long id) {
		User user = findUserById(id);
		user.setIsActive(true);
		userRepo.save(user);

	}

	@Override
	public void deActivateUser(Long id) {
		User user = findUserById(id);
		user.setIsActive(false);
		userRepo.save(user);

	}

	@Override
	public List<UserResponseDTO> searchUser(String keyword) {
		List<User> users = userRepo.searchByNameOrEmail(keyword);
		List<UserResponseDTO> responseList = new ArrayList<>();
		for (User user : users) {
			responseList.add(mapToResponseDTO(user));
		}
		return responseList;

	}

	@Override
	public boolean existsByEmail(String email) {
		return userRepo.existsByEmail(email);
	}

}
