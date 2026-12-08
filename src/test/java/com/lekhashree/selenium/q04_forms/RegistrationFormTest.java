package com.lekhashree.selenium.q04_forms;

import com.lekhashree.selenium.base.BaseTest;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.io.File;
import java.nio.file.Files;
import java.time.Duration;
import java.util.List;

/** Q4: Automating Complex Web Forms and User Interactions (Tasks 16-20). */
public class RegistrationFormTest extends BaseTest {

    @Test(description = "Tasks 16-20: complete registration with dynamic dropdown, enabled-on-demand checkboxes and upload")
    public void completeRegistrationProcess() throws Exception {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        driver.get(pageUrl("admission.html"));

        // Text box
        driver.findElement(By.id("studentName")).sendKeys("Lekhashree");

        // Radio button
        WebElement female = driver.findElement(By.id("genderFemale"));
        female.click();
        Assert.assertTrue(female.isSelected(), "Female radio should be selected");

        // Dynamic dropdown: wait until the options are loaded, then use the Select class
        wait.until(d -> new Select(d.findElement(By.id("department"))).getOptions().size() > 1);
        Select department = new Select(driver.findElement(By.id("department")));
        Assert.assertFalse(department.isMultiple());
        department.selectByVisibleText("ECE");
        Assert.assertEquals(department.getFirstSelectedOption().getText(), "ECE");

        // Task 18: checkboxes enabled only after department selection
        wait.until(ExpectedConditions.elementToBeClickable(By.id("skillVlsi")));
        Assert.assertFalse(driver.findElement(By.id("skillJava")).isEnabled(), "Java is for CSE only");
        for (String id : List.of("skillVlsi", "skillEmbedded")) {
            WebElement checkbox = driver.findElement(By.id(id));
            if (!checkbox.isSelected()) {
                checkbox.click();
            }
            Assert.assertTrue(checkbox.isSelected());
        }

        // Task 17: multi-select dropdown
        Select languages = new Select(driver.findElement(By.id("languages")));
        Assert.assertTrue(languages.isMultiple());
        languages.selectByVisibleText("English");
        languages.selectByVisibleText("Tamil");
        Assert.assertEquals(languages.getAllSelectedOptions().size(), 2);

        // Task 19: file upload - send the absolute path to the <input type="file">
        File certificate = File.createTempFile("certificate", ".pdf");
        certificate.deleteOnExit();
        Files.writeString(certificate.toPath(), "dummy certificate content");
        driver.findElement(By.id("certificate")).sendKeys(certificate.getAbsolutePath());
        Assert.assertEquals(driver.findElement(By.id("fileName")).getText(), certificate.getName());

        // Submit + validation
        driver.findElement(By.id("submitBtn")).click();
        Assert.assertEquals(driver.findElement(By.id("result")).getText(), "Registration successful for Lekhashree");
        String summary = driver.findElement(By.id("summary")).getText();
        Assert.assertTrue(summary.contains("Gender=Female"), summary);
        Assert.assertTrue(summary.contains("Dept=ECE"), summary);
        Assert.assertTrue(summary.contains("Skills=VLSI|Embedded C"), summary);
        Assert.assertTrue(summary.contains("Languages=English|Tamil"), summary);
        Assert.assertTrue(summary.contains("File=" + certificate.getName()), summary);
    }

    @Test(description = "Negative validation: mandatory fields missing")
    public void submitWithoutMandatoryFieldsShowsError() {
        driver.get(pageUrl("admission.html"));
        driver.findElement(By.id("submitBtn")).click();
        Assert.assertEquals(driver.findElement(By.id("result")).getText(), "Please fill all mandatory fields");
    }
}
