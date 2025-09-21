package com.example.userserviceSofein.controller;

import com.example.userserviceSofein.dto.CreateUserDto;
import com.example.userserviceSofein.dto.UpdateUserDto;
import com.example.userserviceSofein.dto.UserDto;
import com.example.userserviceSofein.resource.UserResource;
import com.example.userserviceSofein.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/users")
@Tag(name = "User Management", description = "CRUD операции для управления пользователями")
public class UserController {

    private final UserService userService;
    private final UserResource userResource;

    public UserController(UserService userService, UserResource userResource) {
        this.userService = userService;
        this.userResource = userResource;
    }

    @Operation(summary = "Получить всех пользователей", description = "Возвращает список всех пользователей с HATEOAS-ссылками")
    @ApiResponse(responseCode = "200", description = "Список пользователей успешно получен")
    @GetMapping
    public CollectionModel<EntityModel<UserDto>> getAll() {
        List<UserDto> users = userService.getAllUsers();
        return userResource.toCollectionModel(users);
    }

    @Operation(summary = "Получить пользователя по ID", description = "Возвращает одного пользователя по ID")
    @ApiResponse(responseCode = "200", description = "Пользователь найден")
    @ApiResponse(responseCode = "404", description = "Пользователь не найден", content = @Content)
    @GetMapping("/{id}")
    public EntityModel<UserDto> getById(
            @Parameter(description = "ID пользователя", required = true)
            @PathVariable Long id) {
        UserDto user = userService.getUserById(id);
        return userResource.toModel(user);
    }

    @Operation(summary = "Создать нового пользователя", description = "Создаёт нового пользователя и отправляет событие в Kafka")
    @ApiResponse(responseCode = "201", description = "Пользователь успешно создан")
    @ApiResponse(responseCode = "400", description = "Некорректные данные", content = @Content)
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<EntityModel<UserDto>> create(
            @Valid @RequestBody CreateUserDto dto) {
        UserDto created = userService.createUser(dto);

        // Преобразуем в HATEOAS-ресурс
        EntityModel<UserDto> resource = userResource.toModel(created);

        return ResponseEntity
                .created(resource.getRequiredLink("self").toUri())
                .body(resource);
    }

    @Operation(summary = "Обновить пользователя", description = "Обновляет данные пользователя по ID")
    @ApiResponse(responseCode = "200", description = "Пользователь успешно обновлён")
    @ApiResponse(responseCode = "404", description = "Пользователь не найден")
    @PutMapping("/{id}")
    public ResponseEntity<EntityModel<UserDto>> update(
            @Parameter(description = "ID пользователя", required = true)
            @PathVariable Long id,
            @Valid @RequestBody UpdateUserDto dto) {
        UserDto updated = userService.updateUser(id, dto);
        EntityModel<UserDto> resource = userResource.toModel(updated);
        return ResponseEntity.ok(resource);
    }

    @Operation(summary = "Удалить пользователя", description = "Удаляет пользователя по ID")
    @ApiResponse(responseCode = "204", description = "Пользователь успешно удалён")
    @ApiResponse(responseCode = "404", description = "Пользователь не найден")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }
}