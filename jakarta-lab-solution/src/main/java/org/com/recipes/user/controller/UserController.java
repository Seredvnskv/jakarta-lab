package org.com.recipes.user.controller;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import jakarta.annotation.security.PermitAll;
import jakarta.annotation.security.RolesAllowed;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import org.com.recipes.core.exception.impl.NotFoundException;
import org.com.recipes.core.representation.collection.CollectionRepresentation;
import org.com.recipes.core.security.Roles;
import org.com.recipes.user.dto.CreateUserDto;
import org.com.recipes.user.dto.UpdateUserDto;
import org.com.recipes.user.dto.UserDto;
import org.com.recipes.user.entity.id.UserId;
import org.com.recipes.user.service.UserService;

@Path("/users")
@RequestScoped
@RolesAllowed({Roles.ADMIN, Roles.USER})
@Produces(MediaType.APPLICATION_JSON + ";charset=UTF-8")
@Consumes(MediaType.APPLICATION_JSON)
@NoArgsConstructor(access = AccessLevel.PROTECTED, force = true)
public class UserController {

    private static final String PNG = "image/png";
    private static final String JPEG = "image/jpeg";

    private final UserService userService;

    @Inject
    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GET
    @RolesAllowed(Roles.ADMIN)
    public CollectionRepresentation<UserDto> findAll() {
        return userService.findAll();
    }

    @GET
    @Path("/{id}")
    public UserDto find(@PathParam("id") String id) {
        return userService.find(UserId.from(id))
                .orElseThrow(() -> new NotFoundException("User with id " + id + " not found"));
    }

    @POST
    @PermitAll
    public Response create(CreateUserDto dto, @Context UriInfo uriInfo) {
        UserDto created = userService.create(dto);
        return Response.created(uriInfo.getAbsolutePathBuilder().path(created.id()).build())
                .entity(created)
                .build();
    }

    @PATCH
    @Path("/{id}")
    public UserDto update(@PathParam("id") String id, UpdateUserDto dto) {
        return userService.update(UserId.from(id), dto);
    }

    @DELETE
    @Path("/{id}")
    public void delete(@PathParam("id") String id) {
        userService.delete(UserId.from(id));
    }

    @GET
    @Path("/{id}/avatar")
    @Produces({PNG, JPEG})
    public Response findAvatar(@PathParam("id") String id) {
        byte[] avatar = userService.findAvatar(UserId.from(id));
        return Response.ok(avatar).type(userService.avatarMediaType(avatar)).build();
    }

    @PUT
    @Path("/{id}/avatar")
    @Consumes({PNG, JPEG})
    @Produces({PNG, JPEG})
    public Response updateAvatar(@PathParam("id") String id, byte[] avatar) {
        byte[] saved = userService.updateAvatar(UserId.from(id), avatar);
        return Response.ok(saved).type(userService.avatarMediaType(saved)).build();
    }

    @DELETE
    @Path("/{id}/avatar")
    public void deleteAvatar(@PathParam("id") String id) {
        userService.deleteAvatar(UserId.from(id));
    }
}
