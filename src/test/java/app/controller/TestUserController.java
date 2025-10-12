package app.controller;

import app.dto.UserDto;
import app.service.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


@WebMvcTest(UserController.class)
public class TestUserController {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private UserService userService;

    private UserDto sampleUser;

    @BeforeEach
    void setUp() {
        sampleUser = UserDto.builder()
                .id(1L)
                .name("Ivan")
                .email("ivan@test.com")
                .age(25)
                .createdAt(LocalDateTime.now())
                .build();
    }

    @Test
    void testGetAll() throws Exception {
        Mockito.when(userService.getAllUsers()).thenReturn(List.of(sampleUser));

        mockMvc.perform(get("/api/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(sampleUser.getId()))
                .andExpect(jsonPath("$[0].name").value(sampleUser.getName()));
    }

    @Test
    void testGetById() throws Exception {
        Mockito.when(userService.getUserById(anyLong())).thenReturn(sampleUser);

        mockMvc.perform(get("/api/users/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(sampleUser.getId()))
                .andExpect(jsonPath("$.name").value(sampleUser.getName()));
    }

    @Test
    void testCreate() throws Exception {
        Mockito.when(userService.createUser(any(UserDto.class))).thenReturn(sampleUser);

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(sampleUser)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(sampleUser.getId()))
                .andExpect(jsonPath("$.name").value(sampleUser.getName()));
    }

    @Test
    void testUpdate() throws Exception {
        Mockito.when(userService.updateUser(anyLong(), any(UserDto.class))).thenReturn(sampleUser);

        mockMvc.perform(put("/api/users/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(sampleUser)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(sampleUser.getId()))
                .andExpect(jsonPath("$.name").value(sampleUser.getName()));
    }

    @Test
    void testDelete() throws Exception {
        Mockito.doNothing().when(userService).deleteUser(anyLong());

        mockMvc.perform(delete("/api/users/1"))
                .andExpect(status().isNoContent());
    }
    //ниже проверка валидации
    @Test
    void testCreateValidationFail() throws Exception {
        UserDto invalidUser = UserDto.builder()
                .name("")
                .email("я емайл")
                .age(150)
                .build();

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidUser)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors").exists());
    }

    @Test
    void testUpdateValidationFail() throws Exception {
        UserDto invalidUser = UserDto.builder()
                .name(")")
                .email("я емайл")
                .age(-5)
                .build();

        mockMvc.perform(put("/api/users/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidUser)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors").exists());
    }

}
