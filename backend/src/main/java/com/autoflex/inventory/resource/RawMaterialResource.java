package com.autoflex.inventory.resource;

import com.autoflex.inventory.dto.RawMaterialDTO;
import com.autoflex.inventory.service.RawMaterialService;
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

@Path("/api/raw-materials")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Tag(name = "Raw Materials", description = "CRUD operations for raw materials")
public class RawMaterialResource {

    @Inject
    RawMaterialService rawMaterialService;

    @GET
    @Operation(summary = "List all raw materials", description = "Returns all registered raw materials with current stock quantities")
    @APIResponse(responseCode = "200", description = "List of raw materials")
    public List<RawMaterialDTO> listAll() {
        return rawMaterialService.listAll();
    }

    @GET
    @Path("/{id}")
    @Operation(summary = "Get raw material by ID", description = "Returns a single raw material by its identifier")
    @APIResponse(responseCode = "200", description = "Raw material found")
    @APIResponse(responseCode = "404", description = "Raw material not found")
    public RawMaterialDTO findById(@PathParam("id") Long id) {
        return rawMaterialService.findById(id);
    }

    @POST
    @Operation(summary = "Create a raw material", description = "Creates a new raw material with code, name, and initial stock quantity")
    @APIResponse(responseCode = "201", description = "Raw material created")
    @APIResponse(responseCode = "400", description = "Invalid input")
    public Response create(@Valid RawMaterialDTO dto) {
        RawMaterialDTO created = rawMaterialService.create(dto);
        return Response.created(URI.create("/api/raw-materials/" + created.id)).entity(created).build();
    }

    @PUT
    @Path("/{id}")
    @Operation(summary = "Update a raw material", description = "Updates an existing raw material's code, name, and stock quantity")
    @APIResponse(responseCode = "200", description = "Raw material updated")
    @APIResponse(responseCode = "404", description = "Raw material not found")
    @APIResponse(responseCode = "400", description = "Invalid input")
    public RawMaterialDTO update(@PathParam("id") Long id, @Valid RawMaterialDTO dto) {
        return rawMaterialService.update(id, dto);
    }

    @DELETE
    @Path("/{id}")
    @Operation(summary = "Delete a raw material", description = "Deletes a raw material if it is not associated with any product")
    @APIResponse(responseCode = "204", description = "Raw material deleted")
    @APIResponse(responseCode = "404", description = "Raw material not found")
    public Response delete(@PathParam("id") Long id) {
        rawMaterialService.delete(id);
        return Response.noContent().build();
    }
}
