package com.example.userserviceSofein.resource;

import com.example.userserviceSofein.controller.UserController;
import com.example.userserviceSofein.dto.UserDto;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@Component
public class UserResource implements RepresentationModelAssembler<UserDto, EntityModel<UserDto>> {

    @Override
    public EntityModel<UserDto> toModel(UserDto user) {
        return EntityModel.of(user,
                linkTo(methodOn(UserController.class).getById(user.id())).withSelfRel(),
                linkTo(methodOn(UserController.class).getAll()).withRel("all-users")
        );
    }

    @Override
    public CollectionModel<EntityModel<UserDto>> toCollectionModel(Iterable<? extends UserDto> entities) {
        CollectionModel<EntityModel<UserDto>> resources = RepresentationModelAssembler.super.toCollectionModel(entities);
        resources.add(linkTo(methodOn(UserController.class).getAll()).withSelfRel());
        return resources;
    }
}
