package de.sidion.jfs.workshop.providerservice;

import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;

import java.util.List;

@Path("/anmeldung")
public class AnmeldungResource {

    @Inject AnmeldungBean anmeldungBean;

    @POST
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes(MediaType.APPLICATION_JSON)
    public Anmeldung add(Anmeldung anmeldung) {
        anmeldungBean.add(anmeldung);
        anmeldungBean.sendAnmeldungErstellt(anmeldung);
        return anmeldung;
    }
}
