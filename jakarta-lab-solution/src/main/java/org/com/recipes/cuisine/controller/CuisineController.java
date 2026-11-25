package org.com.recipes.cuisine.controller;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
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
import org.com.recipes.cuisine.dto.CreateCuisineDto;
import org.com.recipes.cuisine.dto.CuisineDto;
import org.com.recipes.cuisine.dto.UpdateCuisineDto;
import org.com.recipes.cuisine.entity.id.CuisineId;
import org.com.recipes.cuisine.service.CuisineService;

@Path("/cuisines")
@RequestScoped
@RolesAllowed({Roles.ADMIN, Roles.USER})
@Produces(MediaType.APPLICATION_JSON + ";charset=UTF-8")
@Consumes(MediaType.APPLICATION_JSON)
@NoArgsConstructor(access = AccessLevel.PROTECTED, force = true)
public class CuisineController {

    private final CuisineService cuisineService;

    @Inject
    public CuisineController(CuisineService cuisineService) {
        this.cuisineService = cuisineService;
    }

    @GET
    public CollectionRepresentation<CuisineDto> findAll() {
        return cuisineService.findAll();
    }

    @GET
    @Path("/{id}")
    public CuisineDto find(@PathParam("id") String id) {
        return cuisineService.find(CuisineId.from(id))
                .orElseThrow(() -> new NotFoundException("Cuisine with id " + id + " not found"));
    }

    @POST
    @RolesAllowed(Roles.ADMIN)
    public Response create(CreateCuisineDto dto, @Context UriInfo uriInfo) {
        CuisineDto created = cuisineService.create(dto);
        return Response.created(uriInfo.getAbsolutePathBuilder().path(created.id()).build())
                .entity(created)
                .build();
    }

    @PATCH
    @RolesAllowed(Roles.ADMIN)
    @Path("/{id}")
    public CuisineDto update(@PathParam("id") String id, UpdateCuisineDto dto) {
        return cuisineService.update(CuisineId.from(id), dto);
    }

    @DELETE
    @RolesAllowed(Roles.ADMIN)
    @Path("/{id}")
    public void delete(@PathParam("id") String id) {
        cuisineService.delete(CuisineId.from(id));
    }
}
