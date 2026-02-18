package com.autoflex.inventory.resource;

import com.autoflex.inventory.dto.ProductRawMaterialDTO;
import com.autoflex.inventory.service.ProductRawMaterialService;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;
import java.net.URI;
import java.util.List;

@Path("/api/products/{productId}/raw-materials")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Tag(name = "Product-Raw Material Association", description = "Manage which raw materials are required to produce each product")
public class ProductRawMaterialResource {

    @Inject
    ProductRawMaterialService productRawMaterialService;

    @GET
    @Operation(summary = "List raw materials for a product", description = "Returns all raw materials associated with a specific product and their required quantities")
    @APIResponse(responseCode = "200", description = "List of associated raw materials")
    @APIResponse(responseCode = "404", description = "Product not found")
    public List<ProductRawMaterialDTO> findByProductId(@PathParam("productId") Long productId) {
        return productRawMaterialService.findByProductId(productId);
    }

    @POST
    @Operation(summary = "Associate a raw material to a product", description = "Links a raw material to a product with the required quantity per unit")
    @APIResponse(responseCode = "201", description = "Association created")
    @APIResponse(responseCode = "400", description = "Invalid input or material already associated")
    @APIResponse(responseCode = "404", description = "Product or raw material not found")
    public Response addRawMaterial(@PathParam("productId") Long productId, @Valid ProductRawMaterialDTO dto) {
        ProductRawMaterialDTO created = productRawMaterialService.addRawMaterialToProduct(productId, dto);
        return Response.created(
                URI.create("/api/products/" + productId + "/raw-materials/" + created.id)
        ).entity(created).build();
    }

    @PUT
    @Path("/{id}")
    @Operation(summary = "Update required quantity", description = "Updates the required quantity of a raw material for a product")
    @APIResponse(responseCode = "200", description = "Association updated")
    @APIResponse(responseCode = "404", description = "Association not found")
    @APIResponse(responseCode = "400", description = "Invalid input")
    public ProductRawMaterialDTO updateQuantity(
            @PathParam("productId") Long productId,
            @PathParam("id") Long id,
            @Valid ProductRawMaterialDTO dto) {
        return productRawMaterialService.updateQuantity(productId, id, dto);
    }

    @DELETE
    @Path("/{id}")
    @Operation(summary = "Remove raw material from product", description = "Removes the association between a raw material and a product")
    @APIResponse(responseCode = "204", description = "Association removed")
    @APIResponse(responseCode = "404", description = "Association not found")
    public Response removeRawMaterial(@PathParam("productId") Long productId, @PathParam("id") Long id) {
        productRawMaterialService.removeRawMaterialFromProduct(productId, id);
        return Response.noContent().build();
    }
}
