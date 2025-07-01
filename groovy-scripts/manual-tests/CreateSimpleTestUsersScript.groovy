import com.day.cq.commons.jcr.JcrConstants
import com.adobe.aemds.guide.utils.JcrResourceConstants
import java.security.Principal

import static Constants.*

class Constants {
    static final E_MAIL = "email"
    static final GIVEN_NAME = "givenName"
    static final FAMILY_NAME = "familyName"
    static final PROFILE_NODE_NAME = "profile"
    static final PROFILE_PATH = "cq/security/components/profile"
    static final USER_INTERMEDIATE_PATH = "/home/users/epam-mentoring-2-2024"
}

def users = new ArrayList<UserBean>()

users.add(new UserBean("epm-events-notification", "Nimda0", "epm.events.notification@test.com", "EPAM Events Notification Service", ""))
users.add(new UserBean("test-user-1", "Nimda0", "user1@test.com", "User 1", "Test"))
users.add(new UserBean("test-user-2", "Nimda0", "user2@test.com", "User 2", "Test"))
users.add(new UserBean("test-user-3", "Nimda0", "user3@test.com", "User 3", "Test"))

try {
    def userManager = session.getUserManager()

    for (UserBean userBean : users) {
        createUserIfNotExists(userBean, userManager)
    }

    save()
    println "Script executed successfully!"
} catch (RepositoryException exception) {
    log.error("Script execution failed.", exception)
    println "An error occurred during script execution: ${exception}"
}

def createUserIfNotExists(userBean, userManager) {
    def userId = userBean.getUserId()
    def user = null
    try {
        user = userManager.getAuthorizable(userId)
    } catch (RepositoryException exception) {
        log.error("An error occurred while getting the user with id '${userId}'.", exception)
        println "An error occurred while getting the user with id '${userId}'. See log for details."
    }

    if (!user) {
        createUser(userBean, userManager)
        println "User was successfully created under the path '${USER_INTERMEDIATE_PATH}'; ${userBean}"
    } else {
        println "User with id '${userId}' already exists."
    }
}

def createUser(userBean, userManager) {
    try {
        def principal = { -> userBean.getUserId() } as Principal
        def user = userManager.createUser(userBean.getUserId(), userBean.getPassword(), principal, USER_INTERMEDIATE_PATH)
        def userNodePath = userManager.getAuthorizable(user.getID()).getPath()
        if (session.nodeExists(userNodePath)) {
            def userNode = session.getNode(userNodePath)
            def profileNode
            if (!userNode.hasNode(PROFILE_NODE_NAME)) {
                profileNode = userNode.addNode(PROFILE_NODE_NAME)
                profileNode.setPrimaryType(JcrConstants.NT_UNSTRUCTURED)
                profileNode.setProperty(E_MAIL, userBean.getEmail())
                profileNode.setProperty(GIVEN_NAME, userBean.getGivenName())
                profileNode.setProperty(FAMILY_NAME, userBean.getFamilyName())
                profileNode.setProperty(JcrResourceConstants.SLING_RESOURCE_TYPE_PROPERTY, PROFILE_PATH)
            }
        }
    } catch (RepositoryException exception) {
        log.error("An error occurred while creating the user with id '${userId}' under the path '${USER_INTERMEDIATE_PATH}'.", exception)
        println "An error occurred while creating the user with id '${userId}' under the path '${USER_INTERMEDIATE_PATH}'. See log for details."
    }
}

class UserBean {

    private String userId
    private String password
    private String email
    private String givenName
    private String familyName

    UserBean(String userId, String password, String email, String givenName, String familyName) {
        this.userId = userId
        this.password = password
        this.email = email
        this.givenName = givenName
        this.familyName = familyName
    }

    String getUserId() { return userId }

    String getPassword() { return password }

    String getEmail() { return email }

    String getGivenName() { return givenName }

    String getFamilyName() { return familyName }

    @Override
    String toString() {
        return "User(userId='${userId}', email='${email}', givenName='${givenName}', familyName='${familyName}')"
    }
}