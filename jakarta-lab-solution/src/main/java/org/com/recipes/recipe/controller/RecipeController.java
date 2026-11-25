package org.com.recipes.recipe.controller;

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
import org.com.recipes.recipe.dto.CreateRecipeDto;
import org.com.recipes.recipe.dto.RecipeDto;
import org.com.recipes.recipe.dto.UpdateRecipeDto;
import org.com.recipes.recipe.entity.id.RecipeId;
import org.com.recipes.recipe.service.RecipeService;

@Path("/recipes")
@RequestScoped
@RolesAllowed({Roles.ADMIN, Roles.USER})
@Produces(MediaType.APPLICATION_JSON + ";charset=UTF-8")
@Consumes(MediaType.APPLICATION_JSON)
@NoArgsConstructor(access = AccessLevel.PROTECTED, force = true)
public class RecipeController {

    private final RecipeService recipeService;

    @Inject
    public RecipeController(RecipeService recipeService) {
        this.recipeService = recipeService;
    }

    @GET
    public CollectionRepresentation<RecipeDto> findAll() {
        return recipeService.findAll();
    }

    @GET
    @Path("/{id}")
    public RecipeDto find(@PathParam("id") String id) {
        return recipeService.find(RecipeId.from(id))
                .orElseThrow(() -> new NotFoundException("Recipe with id " + id + " not found"));
    }

    @POST
    public Response create(CreateRecipeDto dto, @Context UriInfo uriInfo) {
        RecipeDto created = recipeService.create(dto);
        return Response.created(uriInfo.getAbsolutePathBuilder().path(created.id()).build())
                .entity(created)
                .build();
    }

    @PATCH
    @Path("/{id}")
    public RecipeDto update(@PathParam("id") String id, UpdateRecipeDto dto) {
        return recipeService.update(RecipeId.from(id), dto);
    }

    @DELETE
    @Path("/{id}")
    public void delete(@PathParam("id") String id) {
        recipeService.delete(RecipeId.from(id));
    }
}
