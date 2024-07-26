package de.sidion.jfs.workshop.consumerservice;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;

import java.time.MonthDay;
import java.util.List;
import java.util.Objects;

@Path("/greeting")
@ApplicationScoped
public class GreetingResource {
    @Inject PersonBean personBean;

    @GET
    @Produces(MediaType.TEXT_PLAIN)
    public String hello(@QueryParam("id") Long id, @QueryParam("email") String email) {
        if (Objects.nonNull(id) || Objects.nonNull(email)) {
            var person = personBean.get(id).orElse(personBean.get(email).orElse(null));
            if (Objects.nonNull(person)) {
                return createMessage(person);
            }
        }

        return "Hallo Java Forum!";
    }

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    @Path("/persons")
    public List<Person> getPerson() {
        return personBean.getPersons();
    }

    private String createMessage(Person person) {
        if (todayIsBirthday(person)) {
            return String.format(
                    "Alles Gute zum Geburtstag %s %s!", person.forename(), person.surname());
        }
        return String.format("Hallo %s %s!", person.forename(), person.surname());
    }

    private boolean todayIsBirthday(Person person) {
        if (Objects.isNull(person.birthday())) {
            return false;
        }
        var today = MonthDay.now();
        var birthday = MonthDay.of(person.birthday().getMonth(), person.birthday().getDayOfMonth());
        return today.equals(birthday);
    }
}
