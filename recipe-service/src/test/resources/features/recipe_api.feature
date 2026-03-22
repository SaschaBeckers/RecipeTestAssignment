@api
Feature: Recipe API Management
  As a user of the recipe management system
  I want to perform CRUD operations on recipes via REST API
  So that I can manage my recipe collection

  Background:
    Given the recipe service is running
    And the database is clean

  Scenario: Create a new recipe with valid data
    Given I have a recipe with the following details:
      | title             | Scrambled Eggs           |
      | description       | Simple breakfast         |
      | difficulty        | EASY                     |
      | preparationTime   | 10                       |
      | servings          | 2                        |
    And the recipe has the following ingredients:
      | name   | amount | unit |
      | Eggs   | 4      | PIECE |
      | Butter | 10     | GRAM  |
      | Salt   | 2      | GRAM  |
    When I create the recipe
    Then the recipe should be successfully created with status 201
    And the response should contain the recipe with id

  Scenario: Create a recipe with duplicate title should fail
    Given there is an existing recipe with title "Pasta Carbonara"
    And I have a recipe with title "Pasta Carbonara"
    When I create the recipe
    Then the request should fail with status 409
    And the error message should indicate duplicate title

  Scenario: Create a recipe with invalid data should fail
    Given I have a recipe with the following details:
      | title             |                      |
      | difficulty        | EASY                 |
      | preparationTime   | 10                   |
      | servings          | 2                    |
    And the recipe has empty ingredients
    When I create the recipe
    Then the request should fail with status 400

  Scenario: Retrieve all recipes
    Given there are 3 recipes in the database
    When I retrieve all recipes
    Then I should receive a list with 3 recipes
    And the response status should be 200

  Scenario: Retrieve a specific recipe by ID
    Given there is a recipe with id 1 and title "Pancakes"
    When I retrieve the recipe with id 1
    Then the response should contain a recipe with title "Pancakes"
    And the response status should be 200

  Scenario: Retrieve a non-existing recipe should return 404
    When I retrieve the recipe with id 9999
    Then the request should fail with status 404
    And the error message should indicate recipe not found

  Scenario: Update a recipe with valid data
    Given there is a recipe with id 1 and title "Old Title"
    And I have updated recipe with the following details:
      | title             | New Title             |
      | description       | Updated description   |
      | difficulty        | MEDIUM                |
      | preparationTime   | 20                    |
      | servings          | 4                     |
    When I update the recipe with id 1
    Then the recipe should be successfully updated with status 200
    And the response should contain the updated title "New Title"

  Scenario: Update recipe with duplicate title should fail
    Given there is an existing recipe with title "Recipe A"
    And there is an existing recipe with title "Recipe B" with id 2
    And I have updated recipe with title "Recipe A" with id 2
    When I update the recipe with id 2
    Then the request should fail with status 409

  Scenario: Update non-existing recipe should fail
    Given I have updated recipe with title "Any Recipe"
    When I update the recipe with id 9999
    Then the request should fail with status 404

  Scenario: Delete a recipe
    Given there is a recipe with id 1
    When I delete the recipe with id 1
    Then the recipe should be successfully deleted with status 204
    And the recipe with id 1 should no longer exist

  Scenario: Delete non-existing recipe should fail
    When I delete the recipe with id 9999
    Then the request should fail with status 404
