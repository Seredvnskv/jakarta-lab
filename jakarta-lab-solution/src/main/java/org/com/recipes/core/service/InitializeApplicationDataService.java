package org.com.recipes.core.service;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.security.RunAs;
import jakarta.ejb.DependsOn;
import jakarta.ejb.Singleton;
import jakarta.ejb.Startup;
import jakarta.inject.Inject;
import lombok.extern.java.Log;
import org.com.recipes.core.security.Roles;
import org.com.recipes.cuisine.dto.CreateCuisineDto;
import org.com.recipes.cuisine.service.CuisineService;
import org.com.recipes.recipe.dto.CreateRecipeDto;
import org.com.recipes.recipe.service.RecipeService;
import org.com.recipes.user.dto.CreateUserDto;
import org.com.recipes.user.dto.UpdateUserDto;
import org.com.recipes.user.dto.UserDto;
import org.com.recipes.user.entity.User;
import org.com.recipes.user.entity.id.UserId;
import org.com.recipes.user.repository.UserRepository;
import org.com.recipes.user.service.UserService;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Singleton
@Startup
@Log
@DependsOn("InitializeAdminService")
public class InitializeApplicationDataService {
    private UserService userService;
    private UserRepository userRepository;
    private CuisineService cuisineService;
    private RecipeService recipeService;

    private static final Map<String, String> USERS = Map.of(
            "Ciri", "ciri.jpg",
            "Jaskier", "jaskier.jpg",
            "Triss", "triss.png",
            "Zoltan", "zoltan.jpg"
    );
    private static final Set<String> ADMINS = Set.of("Triss");

    @Inject
    public void setUserService(UserService userService) {
        this.userService = userService;
    }

    @Inject
    public void setUserRepository(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Inject
    public void setCuisineService(CuisineService cuisineService) {
        this.cuisineService = cuisineService;
    }

    @Inject
    public void setRecipeService(RecipeService recipeService) {
        this.recipeService = recipeService;
    }

    @Inject
    private RunAsAdminContext runAsAdminContext;

    @PostConstruct
    public void init() {
        runAsAdminContext.runAs(() -> {
            USERS.forEach(this::createUser);
            createCuisinesAndRecipes();
        });
    }

    private void createUser(String username, String avatarFile) {
        if (userRepository.findByUsername(username).isPresent()) {
            log.info("User " + username + " already initialized.");
            return;
        }
        UserDto user = userService.create(new CreateUserDto(username, username + "123"));
        UserId id = UserId.from(user.id());
        userService.updateAvatar(id, loadAvatar(avatarFile));
        if (ADMINS.contains(username)) {
            userService.update(id, new UpdateUserDto(null, null, Roles.ADMIN));
        }
        log.info("Initialized user " + username + ".");
    }

    private void createCuisinesAndRecipes() {
        if (cuisineService.findAll().getSize() > 0) {
            log.info("Cuisines and recipes already initialized.");
            return;
        }

        String polish = createCuisine("Polish", "europe", false);
        recipe(polish, "Zoltan", "Pierogi ruskie", true, "medium", 4, 520,
                "flour", "water", "potatoes", "twaróg", "onion", "salt", "pepper");
        recipe(polish, "Jaskier", "Żurek", false, "medium", 6, 410,
                "sour rye starter", "white sausage", "smoked bacon", "potatoes", "eggs", "garlic", "marjoram");
        recipe(polish, "Ciri", "Bigos", false, "hard", 8, 480,
                "sauerkraut", "white cabbage", "pork shoulder", "kiełbasa", "dried mushrooms", "prunes", "bay leaf");
        recipe(polish, "Triss", "Placki ziemniaczane", true, "easy", 4, 350,
                "potatoes", "onion", "eggs", "flour", "salt", "oil", "sour cream");

        String italian = createCuisine("Italian", "europe", false);
        recipe(italian, "Triss", "Spaghetti carbonara", false, "medium", 2, 650,
                "spaghetti", "guanciale", "egg yolks", "pecorino romano", "black pepper");
        recipe(italian, "Jaskier", "Margherita pizza", true, "medium", 2, 800,
                "flour", "yeast", "tomatoes", "mozzarella", "basil", "olive oil");
        recipe(italian, "Ciri", "Risotto ai funghi", true, "medium", 4, 450,
                "arborio rice", "porcini mushrooms", "vegetable stock", "parmesan", "butter", "white wine", "onion");

        String mexican = createCuisine("Mexican", "america", true);
        recipe(mexican, "Zoltan", "Chili con carne", false, "easy", 6, 550,
                "minced beef", "kidney beans", "tomatoes", "onion", "chili peppers", "cumin", "garlic");
        recipe(mexican, "Ciri", "Guacamole", true, "easy", 4, 230,
                "avocados", "lime", "red onion", "tomato", "jalapeño", "coriander", "salt");
        recipe(mexican, "Triss", "Tacos al pastor", false, "hard", 4, 600,
                "pork shoulder", "pineapple", "guajillo chilies", "achiote paste", "corn tortillas", "onion", "coriander");

        String japanese = createCuisine("Japanese", "asia", false);
        recipe(japanese, "Jaskier", "Miso soup", true, "easy", 4, 90,
                "dashi", "miso paste", "tofu", "wakame", "spring onion");
        recipe(japanese, "Zoltan", "Chicken teriyaki", false, "easy", 2, 480,
                "chicken thighs", "soy sauce", "mirin", "sake", "sugar", "rice");
        recipe(japanese, "Triss", "Ramen tonkotsu", false, "hard", 4, 750,
                "pork bones", "ramen noodles", "chashu pork", "soft-boiled eggs", "nori", "spring onion", "garlic");

        log.info("Initialized cuisines and recipes.");
    }

    private String createCuisine(String name, String continent, boolean spicy) {
        return cuisineService.create(new CreateCuisineDto(name, continent, spicy)).id();
    }

    private void recipe(String cuisineId, String author, String title, boolean vegetarian, String difficulty,
                        int servings, int calories, String... ingredients) {
        User user = userRepository.findByUsername(author)
                .orElseThrow(() -> new IllegalStateException("User " + author + " not initialized"));
        recipeService.create(
                new CreateRecipeDto(cuisineId, title, vegetarian, difficulty, servings, calories, List.of(ingredients)),
                user.getId()
        );
    }

    private static byte[] loadAvatar(String file) {
        try (InputStream input = InitializeApplicationDataService.class.getResourceAsStream("/avatars/" + file)) {
            if (input == null) {
                throw new IllegalStateException("Avatar /avatars/" + file + " not found in resources");
            }
            return input.readAllBytes();
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read avatar /avatars/" + file, e);
        }
    }
}
