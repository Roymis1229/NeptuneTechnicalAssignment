Feature: Book Store page testcase
  @checkBooks @smoke
  Scenario: Confirm if the page is displayed with 3 book titles
    Given User navigates to the Book Store Url
    When Book Store page opens
    Then Books with titles are displayed
      | Everyday Italian    |
      | The Joy of Cooking  |
      | Harry Potter        |
  @checkBookTitle @smoke
  Scenario Outline: Confirm that book title, author, year, and price match
    Given User navigates to the Book Store Url
    When Book Store page opens
    And Book title is "<bookTitle>"
    Then The author is "<author>"
    And The year is "<year>"
    And The price is "<price>"
  Examples:
    | bookTitle     | author        | year  | price |
    | Harry Potter  | J K. Rowling  | 2005  | 29.99 |