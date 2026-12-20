package tests;

import Base.BaseTest;
import org.testng.Assert;
import org.testng.annotations.Test;



public class GoogleTest extends BaseTest {

    @Test
    public void openGoogleTest() {

        driver.get("https://www.google.com");

        String title = driver.getTitle();

        System.out.println("Page Title: " + title);

        Assert.assertTrue(
                title.toLowerCase().contains("google"),
                "Google title was not found"
        );
    }
}