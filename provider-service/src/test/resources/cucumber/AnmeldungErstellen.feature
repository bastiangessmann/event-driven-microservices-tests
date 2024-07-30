Feature: AnmeldungErstellen

  Scenario: Erstellung einer Anmeldung
    Given Workshop Anmeldung ist geladen
    When Anmeldung wird erfasst
    Then Anmeldung wird veröffentlicht
    And Event AnmeldungErstellt mit Provider State Anmeldung entspricht dem gültigen Format