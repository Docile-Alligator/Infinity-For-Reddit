package ml.docilealligator.infinityforreddit.postfilter;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.Arrays;

import ml.docilealligator.infinityforreddit.post.Post;

public class PostFilterTest {
    private static Post postWithComments(int nComments) {
        return new Post(
                "id", "t3_id", "test", "r/test",
                "author", "t2_author", null, null, 0L,
                "title", "/r/test/comments/id/title/",
                0, Post.TEXT_TYPE, 0, nComments, 0, "",
                false, false, false, false, false, false, false,
                false, false, false, false, 0L, null, false, false,
                null, null);
    }

    private static PostFilter filterWithComments(int minComments, int maxComments) {
        PostFilter postFilter = new PostFilter();
        postFilter.minComments = minComments;
        postFilter.maxComments = maxComments;
        return postFilter;
    }

    @Test
    public void maxCommentsZeroOnlyAllowsPostsWithoutComments() {
        PostFilter postFilter = filterWithComments(-1, 0);

        assertTrue(PostFilter.isPostAllowed(postWithComments(0), postFilter));
        assertFalse(PostFilter.isPostAllowed(postWithComments(1), postFilter));
    }

    @Test
    public void minCommentsZeroAllowsPostsWithoutComments() {
        PostFilter postFilter = filterWithComments(0, -1);

        assertTrue(PostFilter.isPostAllowed(postWithComments(0), postFilter));
        assertTrue(PostFilter.isPostAllowed(postWithComments(1), postFilter));
    }

    @Test
    public void negativeCommentLimitsMeanNoRestriction() {
        PostFilter postFilter = filterWithComments(-1, -1);

        assertTrue(PostFilter.isPostAllowed(postWithComments(0), postFilter));
        assertTrue(PostFilter.isPostAllowed(postWithComments(100), postFilter));
    }

    @Test
    public void mergingKeepsZeroMaxCommentsOverUnlimited() {
        PostFilter zeroMax = filterWithComments(-1, 0);
        PostFilter unlimited = filterWithComments(-1, -1);

        assertEquals(0, PostFilter.mergePostFilter(Arrays.asList(zeroMax, unlimited)).maxComments);
        assertEquals(0, PostFilter.mergePostFilter(Arrays.asList(unlimited, zeroMax)).maxComments);
    }

    @Test
    public void mergingKeepsRestrictiveMaxCommentsOverUnlimited() {
        PostFilter maxFive = filterWithComments(-1, 5);
        PostFilter unlimited = filterWithComments(-1, -1);

        assertEquals(5, PostFilter.mergePostFilter(Arrays.asList(maxFive, unlimited)).maxComments);
        assertEquals(5, PostFilter.mergePostFilter(Arrays.asList(unlimited, maxFive)).maxComments);
    }

    @Test
    public void mergingCommentLimitsPicksMostRestrictiveValues() {
        PostFilter first = filterWithComments(0, 5);
        PostFilter second = filterWithComments(3, 0);

        PostFilter merged = PostFilter.mergePostFilter(Arrays.asList(first, second));

        assertEquals(3, merged.minComments);
        assertEquals(0, merged.maxComments);
        assertFalse(PostFilter.isPostAllowed(postWithComments(1), merged));
    }

    @Test
    public void mergingUnlimitedCommentLimitsStaysUnlimited() {
        PostFilter merged = PostFilter.mergePostFilter(Arrays.asList(
                filterWithComments(-1, -1),
                filterWithComments(-1, -1)));

        assertEquals(-1, merged.minComments);
        assertEquals(-1, merged.maxComments);
    }
}
