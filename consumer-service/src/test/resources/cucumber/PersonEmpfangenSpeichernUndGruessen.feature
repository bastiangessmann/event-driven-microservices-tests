Feature: Person empfangen, speichern und grüßen

  Scenario: Empfangen, speichern und grüßen einer Person
    Given Event PersonChanged mit Provider State Person ist im Topic veröffentlicht
    When Person wird empfangen und gespeichert
    And Person wird per E-Mail-Adresse helena.adam@sidion.de gesucht
    Then "Helena Adam" wird gegrüßt

  Scenario: Empfangen, speichern und grüßen einer Person mit Geburtsdatum
    Given Event PersonChanged mit Provider State PersonWithBirthday ist im Topic veröffentlicht
    When Person wird empfangen und gespeichert
    And Person wird per E-Mail-Adresse helena.adam@sidion.de gesucht
    Then "Helena Adam" wird zum Geburtstag gratuliert