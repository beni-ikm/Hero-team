package runtime.hero.api;

import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import runtime.hero.api.dto.AddItemRequest;
import runtime.hero.api.dto.CreateHeroRequest;
import runtime.hero.api.dto.EquipItemRequest;
import runtime.hero.api.UseItemRequest;
import runtime.hero.api.AttackHeroRequest;
import runtime.hero.application.*;
import runtime.hero.domain.equipment.ItemCategory;
import runtime.shared.api.ApiException;
import runtime.shared.api.AuthExtractor;
import runtime.shared.api.TokenAuthenticator;

import java.net.URI;
import java.util.List;

@Path("/heroes")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class HeroResource {

    private final CreateHeroUseCase createHeroUseCase;
    //H2
    private final ListHeroesUseCase listHeroesUseCase;
    //H2
    //H3
    private final GetHeroUseCase getHeroUseCase;
    //H3
    //H7
    private final EquipItemUseCase equipItemUseCase;
    //H7
    //H8
    private final UnequipItemUseCase unequipItemUseCase;
    //H8
    //H10
    private final AddItemToInventoryUseCase addItemToInventoryUseCase;
    //H10
    private final UseItemUseCase useItemUseCase;
    private final AttackHeroUseCase attackHeroUseCase;
    private final TokenAuthenticator tokenAuthenticator;

    @Inject
    public HeroResource(CreateHeroUseCase createHeroUseCase,
                        ListHeroesUseCase listHeroesUseCase,
                        GetHeroUseCase getHeroUseCase,
                        EquipItemUseCase equipItemUseCase,
                        UnequipItemUseCase unequipItemUseCase,
                        AddItemToInventoryUseCase addItemToInventoryUseCase,
                        UseItemUseCase useItemUseCase,
                        AttackHeroUseCase attackHeroUseCase,
                        TokenAuthenticator tokenAuthenticator) {
        this.createHeroUseCase = createHeroUseCase;
        //H2
        this.listHeroesUseCase = listHeroesUseCase;
        //H2
        //H3
        this.getHeroUseCase = getHeroUseCase;
        //H3
        //H7
        this.equipItemUseCase = equipItemUseCase;
        //H7
        //H8
        this.unequipItemUseCase = unequipItemUseCase;
        //H8
        //H10
        this.addItemToInventoryUseCase = addItemToInventoryUseCase;
        //H10
        this.useItemUseCase = useItemUseCase;
        this.attackHeroUseCase = attackHeroUseCase;
        this.tokenAuthenticator = tokenAuthenticator;
    }

    //H2
    @GET
    public List<HeroSummaryOutput> listHeroes(@Context HttpHeaders headers) {
        String playerId = AuthExtractor.requirePlayerId(headers, tokenAuthenticator);
        return listHeroesUseCase.execute(new ListHeroesCommand(playerId));
    }

    //H3
    @GET
    @Path("/{heroId}")
    public HeroOutput getHero(@Context HttpHeaders headers, @PathParam("heroId") String heroId) {
        String playerId = AuthExtractor.requirePlayerId(headers, tokenAuthenticator);
        return getHeroUseCase.execute(new GetHeroCommand( playerId, heroId));
    }

    //H7
    @PUT
    @Path("/{heroId}/weapon")
    public HeroOutput equipWeapon(@Context HttpHeaders headers, @PathParam("heroId") String heroId,
                                  EquipItemRequest request) {
        return equip(headers, heroId, ItemCategory.WEAPON, request);
    }

    //H7
    @PUT
    @Path("/{heroId}/armor")
    public HeroOutput equipArmor(@Context HttpHeaders headers, @PathParam("heroId") String heroId,
                                 EquipItemRequest request) {
        return equip(headers, heroId, ItemCategory.ARMOR, request);
    }

    private HeroOutput equip(HttpHeaders headers, String heroId, ItemCategory slot, EquipItemRequest request) {
        String playerId = AuthExtractor.requirePlayerId(headers, tokenAuthenticator);

        if (request == null || request.item() == null) {
            throw new ApiException(400, "INVALID_REQUEST", "The field 'item' is required.");
        }
        return equipItemUseCase.execute(new EquipItemCommand(playerId, heroId, slot, request.item()));
    }

    //H8
    @DELETE
    @Path("/{heroId}/weapon")
    public HeroOutput unequipWeapon(@Context HttpHeaders headers, @PathParam("heroId") String heroId) {
        String playerId = AuthExtractor.requirePlayerId(headers, tokenAuthenticator);
        return unequipItemUseCase.execute(new UnequipItemCommand(playerId, heroId, ItemCategory.WEAPON));
    }

    //H8
    @DELETE
    @Path("/{heroId}/armor")
    public HeroOutput unequipArmor(@Context HttpHeaders headers, @PathParam("heroId") String heroId) {
        String playerId = AuthExtractor.requirePlayerId(headers, tokenAuthenticator);
        return unequipItemUseCase.execute(new UnequipItemCommand(playerId, heroId, ItemCategory.ARMOR));
    }

    //H10
    @POST
    @Path("/{heroId}/inventory")
    public Response addItemToInventory(@Context HttpHeaders headers, @PathParam("heroId") String heroId,
                                       AddItemRequest request) {
        String playerId = AuthExtractor.requirePlayerId(headers, tokenAuthenticator);

        if (request == null || request.item() == null) {
            throw new ApiException(400, "INVALID_REQUEST", "The field 'item' is required.");
        }
        HeroOutput hero = addItemToInventoryUseCase.execute(
                new AddItemToInventoryCommand(playerId, heroId, request.item()));
        return Response.status(Response.Status.CREATED).entity(hero).build();
    }

    @POST
    public Response createHero(@Context HttpHeaders headers, CreateHeroRequest request) {
        String playerId = AuthExtractor.requirePlayerId(headers, tokenAuthenticator);

        if (request == null || request.abilities() == null) {
            throw new ApiException(400, "INVALID_REQUEST",
                    "The body of the request and 'abilities' are required.");
        }
        CreateHeroRequest.AbilitiesRequest a = request.abilities();

        HeroOutput hero = createHeroUseCase.execute(new CreateHeroCommand(
                playerId, request.name(), request.species(), request.heroClass(),
                a.strength(), a.dexterity(), a.constitution(),
                a.intelligence(), a.wisdom(), a.charisma()));

        return Response.created(URI.create("/heroes/" + hero.id())).entity(hero).build();
    }

    @POST
    @Path("/{heroId}/item-uses")
    public UseItemResult useItem(
            @Context HttpHeaders headers,
            @PathParam("heroId") String heroId,
            UseItemRequest request) {
        String playerId = AuthExtractor.requirePlayerId(headers, tokenAuthenticator);
        if (request == null || request.equipmentId() == null || request.equipmentId().isBlank()) {
            throw new ApiException(400, "INVALID_REQUEST", "The field 'equipmentId' is required.");
        }
        return useItemUseCase.execute(new UseItemCommand(playerId, heroId, request.equipmentId()));
    }

    @POST
    @Path("/{heroId}/attacks")
    public AttackHeroResult attack(
            @Context HttpHeaders headers,
            @PathParam("heroId") String heroId,
            AttackHeroRequest request) {
        String playerId = AuthExtractor.requirePlayerId(headers, tokenAuthenticator);
        if (request == null || request.targetHeroId() == null || request.targetHeroId().isBlank()) {
            throw new ApiException(400, "INVALID_REQUEST", "The field 'targetHeroId' is required.");
        }
        return attackHeroUseCase.execute(
                new AttackHeroCommand(playerId, heroId, request.targetHeroId()));
    }

}
