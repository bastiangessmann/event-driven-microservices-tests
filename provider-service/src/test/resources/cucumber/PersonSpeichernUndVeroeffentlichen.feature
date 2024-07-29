Feature: PersonSpeichernUndVeroeffentlichen

  Scenario: Speichern und veröffentlichen einer Person
    Given Person ist geladen
    When Person wird gespeichert
    Then Person wird veröffentlicht
    And Event PersonChanged mit Provider State Person entspricht dem gültigen Format

  Scenario: Speichern und veröffentlichen einer Person mit Geburtsdatum
    Given PersonWithBirthday ist geladen
    When Person wird gespeichert
    Then Person wird veröffentlicht
    And Event PersonChanged mit Provider State PersonWithBirthday entspricht dem gültigen Format