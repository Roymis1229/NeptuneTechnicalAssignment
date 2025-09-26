Feature: Table testcase
  @table @smoke
  Scenario Outline: Verify that Country of Company matches
    Given User navigates to the Table Url
    When Table page opens
    Then Country of "<company>" is "<country>"
  Examples:
    | company                       | country |
    | Magazzini Alimentari Riuniti	| Italy   |