package com.autoflex.inventory.resource;

import com.autoflex.inventory.dto.ProductDTO;
import com.autoflex.inventory.service.ProductService;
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

@Path("/api/products")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Tag(name = "Products", description = "CRUD operations for products")
public class ProductResource {

    @Inject
    ProductService productService;

    @GET
    @Operation(summary = "List all products", description = "Returns all registered products with their associated raw materials")
    @APIResponse(responseCode = "200", description = "List of products")
    public List<ProductDTO> listAll() {
        return productService.listAll();
    }

    @GET
    @Path("/{id}")
    @Operation(summary = "Get product by ID", description = "Returns a single product by its identifier")
    @APIResponse(responseCode = "200", description = "Product found")
    @APIResponse(responseCode = "404", description = "Product not found")
    public ProductDTO findById(@PathParam("id") Long id) {
        return productService.findById(id);
    }

    @POST
    @Operation(summary = "Create a product", description = "Creates a new product with code, name, and value")
    @APIResponse(responseCode = "201", description = "Product created")
    @APIResponse(responseCode = "400", description = "Invalid input")
    public Response create(@Valid ProductDTO dto) {
        ProductDTO created = productService.create(dto);
        return Response.created(URI.create("/api/products/" + created.id)).entity(created).build();
    }

    @PUT
    @Path("/{id}")
    @Operation(summary = "Update a product", description = "Updates an existing product's code, name, and value")
    @APIResponse(responseCode = "200", description = "Product updated")
    @APIResponse(responseCode = "404", description = "Product not found")
    @APIResponse(responseCode = "400", description = "Invalid input")
    public ProductDTO update(@PathParam("id") Long id, @Valid ProductDTO dto) {
        return productService.update(id, dto);
    }

    @DELETE
    @Path("/{id}")
    @Operation(summary = "Delete a product", description = "Deletes a product and all its raw material associations")
    @APIResponse(responseCode = "204", description = "Product deleted")
    @APIResponse(responseCode = "404", description = "Product not found")
    public Response delete(@PathParam("id") Long id) {
        productService.delete(id);
        return Response.noContent().build();
    }
}
