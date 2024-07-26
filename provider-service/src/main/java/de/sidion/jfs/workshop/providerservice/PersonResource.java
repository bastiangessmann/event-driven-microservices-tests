package de.sidion.jfs.workshop.providerservice;

import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;

import java.util.List;

@Path("/person")
public class PersonResource {

    @Inject PersonBean personBean;

    @GET
    @Path("/all")
    @Produces(MediaType.APPLICATION_JSON)
    public List<Person> getAll() {
        return personBean.getPersons();
    }

    @POST
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes(MediaType.APPLICATION_JSON)
    public Person add(Person person) {
        personBean.add(person);
        personBean.sendPersonChanged(person);
        return person;
    }

    @DELETE
    @Path("/delete")
    public void removePerson(@QueryParam("id") Long id) {
        personBean.remove(id);
    }

    @GET
    @Path("/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    public Person getPersonById(@PathParam("id") Long id) {
        return personBean.get(id);
    }

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    @Path("/sendAll")
    public List<Person> sendAll() {
        var persons = personBean.getPersons();
        persons.forEach(personBean::sendPersonChanged);
        return persons;
    }

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    @Path("/send/{id}")
    public Person send(@PathParam("id") Long id) {
        Person person = personBean.get(id);
        personBean.sendPersonChanged(person);
        return person;
    }
}
