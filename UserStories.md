# WildTrack - Animal Migration Tracker

## User Stories & Acceptance Criteria

## 1. Overview
The Animal Migration Tracker is designed to provide a unified platform for visualizing, tracking and analyzing animal migration data. The system supports three main user types: Explorers, Researchers and Admins.

## 2. Explorer User Stories
Explorer functionality focuses on accessible exploration of migration routes, species information, conservation details and citizen-reported sightings.

### US-E01 - View migration map

**User Story:** As an Explorer, I want to view animal migration routes and species locations on an interactive map so that I can understand where animals migrate.

**Acceptance Criteria**

- **AC-01:** Given I am on the migration map, when the map loads, then migration routes and available species locations are displayed.
- **AC-02:** Given migration data exists for a species, when I select that species, then its relevant migration route/location data is displayed.
- **AC-03:** Given multiple migration routes are present, when I interact with the map, then I can distinguish between the available routes/species.
- **AC-04:** The map should provide appropriate feedback when no migration data is available for the selected area or species.
- **AC-05:** The map should remain usable when zooming and navigating between regions.

### US-E02 - Search for a species

**User Story:** As an Explorer, I want to search for a species so that I can quickly find information about an animal I am interested in.

**Acceptance Criteria**

- **AC-01:** Given I am using the search function, when I enter a species name, then matching species are displayed.
- **AC-02:** Search results clearly identify the species.
- **AC-03:** Given there are no matching species, when I perform a search, then the system informs me that no results were found.
- **AC-04:** Search supports partial matching if partial matching is implemented.

### US-E03 - Filter migration data

**User Story:** As an Explorer, I want to filter migration data by relevant criteria such as species or region so that I can focus on information that interests me.

**Acceptance Criteria**

- **AC-01:** Given migration data is displayed, when I apply a species filter, then only relevant species data is displayed.
- **AC-02:** Given migration data is displayed, when I apply a region filter, then results are restricted to the selected region.
- **AC-03:** Given multiple filters are available, when I apply more than one, then the displayed results satisfy the selected criteria.
- **AC-04:** I can clear applied filters and return to the broader dataset.
- **AC-05:** If no data matches the filters, the system clearly indicates that no matching results exist.

### US-E04 - View species profile

**User Story:** As an Explorer, I want to view a species profile so that I can learn about the animal and its migration.

**Acceptance Criteria**

- **AC-01:** Given I select a species, when its profile opens, then the specie's relevant information is displayed.
- **AC-02:** The profile contains available fun facts.
- **AC-03:** The profile contains available conservation information.
- **AC-04:** The profile identifies the species clearly.
- **AC-05:** If some information is unavailable, the system does not display misleading or fabricated information.

### US-E05 - Understand conservation status

**User Story:** As an Explorer, I want to see conservation information for a species so that I can understand the conservation importance of the animal.

**Acceptance Criteria**

- **AC-01:** Given a species has conservation information, when I view its profile, then the information is displayed.
- **AC-02:** Conservation information is associated with the correct species.
- **AC-03:** The information is presented in a way that is understandable to a general user.
- **AC-04:** If conservation information is unavailable, this is clearly indicated.

### US-E06 - Log a personal sighting

**User Story:** As an Explorer, I want to record an animal sighting so that I can contribute information to the shared migration dataset.

**Acceptance Criteria**

- **AC-01:** Given I am an authenticated Explorer, when I choose to log a sighting, then I can provide the required sighting information.
- **AC-02:** The system validates required fields before accepting the sighting.
- **AC-03:** Given all required information is valid, when I submit the sighting, then it is stored successfully.
- **AC-04:** After submission, I receive confirmation that the sighting was recorded.
- **AC-05:** The sighting is associated with my account.
- **AC-06:** Invalid or incomplete information cannot be submitted.

### US-E07 - Review my sightings

**User Story:** As an Explorer, I want to view my previously submitted sightings so that I can keep track of my contributions.

**Acceptance Criteria**
- **AC-01:** Given I have submitted sightings, when I access my sightings, then my previous submissions are displayed.
- **AC-02:** I can distinguish between individual sightings.
- **AC-03:** The system does not display another user's private contribution history as my own.
- **AC-04:** If I have not submitted any sightings, the system displays an appropriate empty-state message.

### US-E08 - Correct or manage a submitted sighting

**User Story:** As an Explorer, I want to manage my submitted sighting information so that incorrect information can be corrected where permitted.

**Acceptance Criteria**

- **AC-01:** Given I own a sighting, when the system permits editing, then I can modify the relevant information.
- **AC-02:** Updated information is validated before being saved.
- **AC-03:** Changes are associated with the correct sighting.
- **AC-04:** I cannot modify another user's sighting.
- **AC-05:** The system confirms when an update has been successfully saved.

### US-E09 - Receive feedback on a submitted sighting

**User Story:** As an Explorer, I want to know whether my submitted sighting has been accepted or flagged so that I understand the status of my contribution.

**Acceptance Criteria**

- **AC-01:** A submitted sighting has a clearly identifiable status.
- **AC-02:** If a sighting is flagged or requires moderation, the Explorer can see its status.
- **AC-03:** The system does not incorrectly indicate that an unreviewed sighting has been verified.
- **AC-04:** The Explorer receives appropriate feedback when the status changes, where notifications are supported.

## 3. Researcher User Stories

Researcher functionality supports deeper analysis through filtering, comparison, environmental correlation, historical migration views and notable-pattern alerts.

### US-R01 - Access researcher tools

**User Story:** As a Researcher, I want access to research-specific migration analysis tools so that I can investigate migration patterns.

**Acceptance Criteria**

- **AC-01:** Given I am authenticated as a Researcher, when I access the research area, then researcher-specific tools are available.
- **AC-02:** Users without Researcher permissions cannot access restricted researcher functionality.
- **AC-03:** The available tools are clearly separated from general Explorer functionality.

### US-R02 - Filter migration data by species

**User Story:** As a Researcher, I want to filter migration data by species so that I can study a particular species.

**Acceptance Criteria**

- **AC-01:** I can select one or more species.
- **AC-02:** The displayed migration data updates according to the selected species.
- **AC-03:** Removing the species filter restores the relevant broader dataset.
- **AC-04:** The system indicates when no migration data is available for the selected species.

### US-R03 - Filter migration data by region

**User Story:** As a Researcher, I want to filter migration data by region so that I can investigate migration within specific geographic areas.

**Acceptance Criteria**

- **AC-01:** I can select a region.
- **AC-02:** Only relevant migration data is displayed.
- **AC-03:** I can change the selected region without restarting the analysis.
- **AC-04:** I can clear the region filter.

### US-R04 - Filter migration data by time period

**User Story:** As a Researcher, I want to filter migration data by time period so that I can investigate changes in migration over time.

**Acceptance Criteria**

- **AC-01:** I can specify a relevant time period.
- **AC-02:** The system displays migration data within the selected period.
- **AC-03:** Invalid time ranges are rejected or clearly identified.
- **AC-04:** The results update when the selected time period changes.

### US-R05 - Compare species

**User Story:** As a Researcher, I want to compare migration patterns between species so that I can identify similarities and differences.

**Acceptance Criteria**

- **AC-01:** I can select multiple species for comparison.
- **AC-02:** The system displays comparable migration information for the selected species.
- **AC-03:** The comparison uses the same relevant criteria for each species.
- **AC-04:** The system clearly identifies which data belongs to which species.
- **AC-05:** If insufficient data exists for a selected species, this is clearly indicated.

### US-R06 - Compare regions

**User Story:** As a Researcher, I want to compare migration patterns across regions so that I can identify geographic differences.

**Acceptance Criteria**

- **AC-01:** I can select multiple regions.
- **AC-02:** Migration data for the selected regions is displayed for comparison.
- **AC-03:** Regions are clearly distinguished.
- **AC-04:** The comparison respects any selected species and time filters.

### US-R07 - Compare migration periods

**User Story:** As a Researcher, I want to compare migration patterns across different time periods so that I can identify historical changes.

**Acceptance Criteria**

- **AC-01:** I can select different time periods for comparison.
- **AC-02:** The system displays migration information for each period.
- **AC-03:** The periods are clearly labeled.
- **AC-04:** The system identifies when insufficient historical data exists for a comparison.

### US-R08 - Correlate migration with environmental variables

**User Story:** As a Researcher, I want to correlate migration data with environmental variables so that I can investigate relationships between environmental conditions and animal migration.

**Acceptance Criteria**

- **AC-01:** I can select a migration dataset.
- **AC-02:** I can select an available environmental variable.
- **AC-03:** The system displays the relevant migration and environmental data together.
- **AC-04:** The environmental data corresponds to the relevant geographic/time scope where applicable.
- **AC-05:** The system clearly distinguishes migration data from environmental data.
- **AC-06:** If environmental data is unavailable, the system provides an appropriate message.

### US-R09 - View historical migration patterns

**User Story:** As a Researcher, I want to view historical migration patterns so that I can identify long-term changes in animal movement.

**Acceptance Criteria**

- **AC-01:** Historical migration data can be displayed for supported species.
- **AC-02:** I can navigate between relevant historical periods.
- **AC-03:** Migration patterns are presented in a form that allows meaningful comparison.
- **AC-04:** Missing historical data is clearly identified rather than presented as zero or complete data.

### US-R10 - Identify notable migration changes

**User Story:** As a Researcher, I want the system to identify notable changes in migration patterns so that I can investigate potentially important ecological changes.

**Acceptance Criteria**

- **AC-01:** The system analyses available historical migration information.
- **AC-02:** Significant or notable changes are identified according to defined system criteria.
- **AC-03:** The relevant species, region and/or time period associated with the change are displayed.
- **AC-04:** The system does not label missing data as a migration change.
- **AC-05:** Researchers can access the underlying migration information associated with an alert.

### US-R11 - Receive migration pattern alerts

**User Story:** As a Researcher, I want to receive alerts about notable migration pattern changes so that I can investigate them promptly.

**Acceptance Criteria**

- **AC-01:** An alert is generated when a defined notable pattern change occurs.
- **AC-02:** The alert identifies the relevant species or migration dataset.
- **AC-03:** The alert provides enough information to understand why it was generated.
- **AC-04:** Researchers can access the relevant migration data from the alert.
- **AC-05:** Alerts are only visible to authorized Researcher users.

### US-R12 - Combine research filters

**User Story:** As a Researcher, I want to combine species, region and time filters so that I can perform targeted analysis.

**Acceptance Criteria**

- **AC-01:** I can apply multiple filters simultaneously.
- **AC-02:** The system applies all selected filters to the results.
- **AC-03:** Changing one filter updates the results without unexpectedly removing the others.
- **AC-04:** I can clear individual filters.
- **AC-05:** I can reset all filters.

## 4. Admin User Stories

Admin functionality supports maintenance of species and migration data, user management, moderation and data integrity.

### US-A01 - Access the administration dashboard

**User Story:** As an Admin, I want to access an administration dashboard so that I can manage the platform from one place.

**Acceptance Criteria**

- **AC-01:** Given I am authenticated as an Admin, when I access the administration area, then the dashboard is displayed.
- **AC-02:** Admin-only functionality is available from the dashboard.
- **AC-03:** Non-admin users cannot access the administration dashboard.
- **AC-04:** The dashboard provides clear navigation to species, users and content management.

### US-A02 - Add species data

**User Story:** As an Admin, I want to add species records so that new species can be included in the tracker.

**Acceptance Criteria**

- **AC-01:** I can create a new species record.
- **AC-02:** Required species information must be provided before submission.
- **AC-03:** The system validates the submitted information.
- **AC-04:** A successfully created species becomes available to appropriate users.
- **AC-05:** Duplicate or invalid records are prevented where applicable.

### US-A03 - Edit species data

**User Story:** As an Admin, I want to edit species information so that inaccurate or outdated records can be corrected.

**Acceptance Criteria**

- **AC-01:** I can locate an existing species record.
- **AC-02:** I can modify its supported information.
- **AC-03:** Changes are validated before saving.
- **AC-04:** The updated information is displayed to users after successful saving.
- **AC-05:** The system confirms that the changes were saved.

### US-A04 - Remove or deactivate species data

**User Story:** As an Admin, I want to remove or deactivate inappropriate species records so that users are not presented with invalid data.

**Acceptance Criteria**

- **AC-01:** I can select an existing species record.
- **AC-02:** The system requires confirmation before a destructive action.
- **AC-03:** A removed/deactivated species is no longer presented as an active species.
- **AC-04:** Existing associated information is handled consistently with the system's data policy.
- **AC-05:** The action is restricted to authorized Admins.

### US-A05 - Manage migration data

**User Story:** As an Admin, I want to manage migration data so that the information displayed by the platform remains accurate and up to date.

**Acceptance Criteria**

- **AC-01:** I can access existing migration records.
- **AC-02:** I can add or update supported migration information.
- **AC-03:** Invalid migration data cannot be saved.
- **AC-04:** Migration data is associated with the correct species.
- **AC-05:** Updated data is reflected in relevant Explorer and Researcher functionality.

### US-A06 - Manage user accounts

**User Story:** As an Admin, I want to view and manage user accounts so that the platform remains secure and properly maintained.

**Acceptance Criteria**

- **AC-01:** I can view registered users.
- **AC-02:** User accounts identify their assigned role.
- **AC-03:** I can access relevant account-management actions.
- **AC-04:** Only authorized Admins can perform administrative user actions.
- **AC-05:** Changes to a user's account are reflected in the system.

### US-A07 - Manage user roles

**User Story:** As an Admin, I want to manage user roles so that users receive the appropriate permissions.

**Acceptance Criteria**

- **AC-01:** I can view a user's current role.
- **AC-02:** I can assign an appropriate role where permitted.
- **AC-03:** The system prevents unauthorized users from changing roles
- **AC-04:** Role changes immediately affect access to role-specific functionality.
- **AC-05:** A user cannot gain Admin functionality without appropriate authorization.

### US-A08 - Review submitted sightings

**User Story:** As an Admin, I want to review user-submitted sightings so that inaccurate or inappropriate contributions can be identified.

**Acceptance Criteria**

- **AC-01:** I can access submitted sightings.
- **AC-02:** Each sighting provides sufficient information for review.
- **AC-03:** I can distinguish between different submissions.
- **AC-04:** I can identify the user associated with a submission where appropriate.
- **AC-05:** Sightings can be assigned an appropriate moderation status.

### US-A09 - Moderate reported content

**User Story:** As an Admin, I want to review reported content so that inappropriate or unreliable submissions can be handled.

**Acceptance Criteria**

- **AC-01:** I can view reported submissions.
- **AC-02:** Each report identifies the relevant content.
- **AC-03:** I can review the submitted information before taking action.
- **AC-04:** I can resolve a report using an appropriate moderation outcome.
- **AC-05:** The report's status is updated after resolution.
- **AC-06:** The same report cannot incorrectly remain both unresolved and resolved.

### US-A10 - Flag or reject unreliable sightings

**User Story:** As an Admin, I want to flag or reject unreliable sightings so that poor-quality data does not compromise the shared dataset.

**Acceptance Criteria**

- **AC-01:** I can flag a sighting during moderation.
- **AC-02:** I can reject a sighting where appropriate.
- **AC-03:** The system records the sighting's resulting status.
- **AC-04:** Rejected/flagged data is handled appropriately by migration analysis.
- **AC-05:** The action does not affect unrelated sightings.

### US-A11 - Maintain data integrity

**User Story:** As an Admin, I want to maintain the integrity of species, migration and sighting data so that users can trust the information provided by the platform.

**Acceptance Criteria**

- **AC-01:** Species data is associated with the correct species.
- **AC-02:** Migration data is associated with the correct species and relevant geographic information.
- **AC-03:** Moderated content has an identifiable status.
- **AC-04:** Invalid or incomplete records cannot be treated as valid data.
- **AC-05:** Changes made by Admins are reflected consistently across the platform.

## 5. Cross-Role and System-Critical User Stories

These stories support the operation of the three role-specific feature sets, particularly authentication, authorization, session management and robust handling of data and application errors.

### US-S01 - User authentication

**User Story:** As a user, I want to securely log in so that I can access functionality appropriate to my role.

**Acceptance Criteria**

- **AC-01:** A user can provide valid credentials.
- **AC-02:** Valid credentials allow access to the application.
- **AC-03:** Invalid credentials are rejected.
- **AC-04:** The system identifies the user's role after authentication.
- **AC-05:** Users cannot access functionality outside their permissions.

### US-S02 - Role-based access control

**User Story:** As the system, I want to enforce role-based permissions so that Explorers, Researchers and Admins can only access appropriate functionality.

**Acceptance Criteria**

- **AC-01:** Explorer users can access Explorer functionality.
- **AC-02:** Researcher users can access Researcher functionality.
- **AC-03:** Admin users can access Admin functionality.
- **AC-04:** A user cannot access another role's restricted functionality without permission.
- **AC-05:** Attempted unauthorized access is denied.

### US-S03 - Secure logout

**User Story:** As a user, I want to log out of my account so that my account cannot be accessed by another person using the same device.

**Acceptance Criteria**

- **AC-01:** A logged-in user can log out.
- **AC-02:** After logout, authenticated-only functionality cannot be accessed without logging in again.
- **AC-03:** The user's session is invalidated appropriately.

### US-S04 - Handle unavailable data

**User Story:** As a user, I want the application to clearly handle missing or unavailable migration data so that I do not mistake missing information for actual migration patterns.

**Acceptance Criteria**

- **AC-01:** Missing data is clearly identified.
- **AC-02:** The system does not display missing data as valid observations.
- **AC-03:** The user receives an appropriate message when requested data is unavailable.
- **AC-04:** Research analysis does not incorrectly interpret missing data as zero activity.

### US-S05 - Handle application errors

**User Story:** As a user, I want to receive clear feedback when something goes wrong so that I understand what happened and what I can do next.

**Acceptance Criteria**

- **AC-01:** Failed operations provide a meaningful error message.
- **AC-02:** User-entered information is not unnecessarily lost after an error.
- **AC-03:** The system does not expose technical implementation details to normal users.
- **AC-04:** The user can retry an operation where appropriate.

### US-S06 - Role-Based Dashboard Navigation

**User Story:** As a WildTrack Explorer or Researcher, I want to click the “Wildtrack” name in the navigation bar to return to my role-specific dashboard so that I can quickly access the features available to my role without needing a separate “Back to Dashboard” button.

**Acceptance Criteria**

- **AC-01:** Navigate to the dashboard via the navbar: Given I am logged in to Wildtrack and viewing a page with the navigation bar, when I activate the “Wildtrack” name, then I am taken to the dashboard for my assigned role.

- **AC-02:** Explorer dashboard navigation: Given I am logged in as an EXPLORER, when I activate the “Wildtrack” name, then the EXPLORER dashboard opens and shows only features permitted for Explorers.

- **AC-03:** Researcher dashboard navigation: Given I am logged in as a RESEARCHER, when I activate the “Wildtrack” name, then the RESEARCHER dashboard opens and shows features permitted for Researchers.

- **AC-04:** Role-based access control: Given RESEARCHER has a higher permission level than EXPLORER, when either user opens their dashboard, then the application enforces the user's assigned permissions and prevents EXPLORER users from accessing Researcher-only features.

- **AC-05:** Consistent navigation across pages: Given I am logged in and viewing any page that displays the navigation bar, when I activate the “Wildtrack” name, then I am taken to the correct dashboard regardless of the page I am currently viewing.

- **AC-06:** Remove redundant dashboard buttons: Given the “Wildtrack” name links to my role-specific dashboard, when a page already provides this navigation through the navbar, then a separate “Back to Dashboard” button is not shown unless it provides a distinct necessary function.

- **AC-07:** Migration Map exception: Given the Migration Map does not display a navigation bar, when I use its existing dashboard navigation control, then I am taken to the dashboard for my assigned role.

- **AC-08:** Invalid or missing role: Given the application cannot determine my authenticated role or the role is invalid, when I try to open a dashboard, then the application follows its existing authentication and access-control process and does not grant unauthorized access.

- **AC-09:** Accessible navigation: Given I am viewing a page with the navigation bar, when I use a mouse or keyboard to interact with the “Wildtrack” name, then it is identifiable and operable as a navigation link.

- **AC-10:** Preserve existing functionality: Given dashboard navigation has been implemented, when I use other Wildtrack features, then existing routes, authentication and authorisation continue to work as expected.


