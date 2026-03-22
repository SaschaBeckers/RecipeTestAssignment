@ui
Feature: Recipe UI Management
  As a user of the recipe management system
  I want to interact with recipes through the web interface
  So that I can manage my recipe collection visually

  @create
  Scenario: Create a new recipe and verify it appears in the list
    Given user is on the recipe application homepage
    When user creates a recipe with the following details:
      | field       | value                                     |
      | title       | Pasta Carbonara                           |
      | description | Classic Italian pasta with eggs and bacon |
      | difficulty  | MEDIUM                                    |
      | prep_time   | 20                                        |
      | servings    | 4                                         |
    And user adds the following ingredients:
      | name  | amount | unit  |
      | Pasta | 400    | GRAM  |
      | Eggs  | 3      | PIECE |
      | Bacon | 200    | GRAM  |
    Then recipe is created and price section is displayed
    And recipe appears in the recipes list

  @view
  Scenario: View recipe details including price information
    Given user is on the recipe application homepage
    And there is at least one recipe available
    When user views the first recipe
    Then recipe title is displayed
    And recipe ingredients are shown
    And total price information is displayed

  @delete
  Scenario: Delete a recipe from the details page
    Given user is on the recipe application homepage
    And there is at least one recipe available
    When user views the first recipe
    And user clicks the delete button
    And user confirms the deletion
    Then user is returned to the recipe list
    And recipe count has decreased
