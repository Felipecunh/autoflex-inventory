package com.autoflex.inventory.resource;

import com.autoflex.inventory.dto.ProductionSuggestionDTO;
import com.autoflex.inventory.service.ProductionService;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

@Path("/api/production")
@Produces(MediaType.APPLICATION_JSON)
@Tag(name = "Production", description = "Production planning and suggestion")
public class ProductionResource {

    @Inject
    ProductionService productionService;

    @GET
    @Path("/suggestion")
    @Operation(summary = "Calculate production suggestion",
               description = "Uses a greedy algorithm to determine which products should be produced "
                       + "with available raw materials, prioritizing higher-value products. "
                       + "Returns producible quantities, material usage breakdown, and total estimated value.")
    @APIResponse(responseCode = "200", description = "Production suggestion calculated successfully")
    public ProductionSuggestionDTO getProductionSuggestion() {
        return productionService.calculateProductionSuggestion();
    }
}
