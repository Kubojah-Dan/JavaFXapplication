package com.example.photovideosharingplatform.platform.service;

import com.example.photovideosharingplatform.platform.dao.StoryDao;
import com.example.photovideosharingplatform.platform.model.Story;
import com.example.photovideosharingplatform.platform.util.SessionManager;

import java.util.List;

/**
 * Service class for story-related business logic.
 */
public class StoryService {

    private final StoryDao storyDao;

    public StoryService() {
        this.storyDao = new StoryDao();
    }

    /**
     * Posts a new story for the current user.
     * @param storyData The byte[] of the story media.
     * @return The created Story object.
     * @throws Exception if user is not logged in or data is empty.
     */
    public Story postStory(byte[] storyData) throws Exception {
        if (!SessionManager.isLoggedIn()) {
            throw new Exception("You must be logged in to post a story.");
        }
        if (storyData == null || storyData.length == 0) {
            throw new Exception("Story media cannot be empty.");
        }

        Story newStory = new Story();
        newStory.setUserId(SessionManager.getCurrentUser().getUserId());
        newStory.setStoryData(storyData);

        Story createdStory = storyDao.createStory(newStory);
        if (createdStory == null) {
            throw new Exception("Failed to post story.");
        }
        return createdStory;
    }

    /**
     * Gets all active (non-expired) stories from all users.
     * @return A list of active Story objects.
     */
    public List<Story> getActiveStories() {
        return storyDao.getActiveStories();
    }
}