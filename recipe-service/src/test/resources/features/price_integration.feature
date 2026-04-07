@api
Feature: Price Calculation Integration
  As a user
  I want to calculate the total price of a recipe
  So that I know the cost of preparing a dish

  Background:
    Given the recipe service is running
    And the price calculator service is running
    And the database is clean

  Scenario: Calculate price for a recipe with multiple ingredients
    Given there is a recipe with id 1 and the following ingredients:
      | name   | amount | unit |
      | Eggs   | 4      | PIECE |
      | Butter | 10     | GRAM  |
      | Salt   | 2      | GRAM  |
    When I calculate the price for recipe with id 1
    Then the calculated price should be correct
    And the total price should include all ingredients

  @service-isolation
  Scenario: Handle price calculator unavailable gracefully
    Given there is a recipe with id 1 and the following ingredients:
      | name | amount | unit  |
      | Eggs | 2      | PIECE |
    And the price calculator service is not available
    When I calculate the price for recipe with id 1
    Then the request should fail with an appropriate error status
    And the error message should indicate service unavailable

  Scenario: Calculate price with invalid recipe ID
    Given the price calculator service is running
    When I calculate the price for recipe with id 9999
    Then the request should fail with status 404
