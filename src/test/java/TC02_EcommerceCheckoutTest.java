import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class TC02_EcommerceCheckoutTest extends BaseTest {

    @Test
    public void testAddToCartAndCheckout() throws InterruptedException {
        System.out.println("=== Esecuzione TC02: Transazione E-commerce ===");
        driver.get("https://automationexercise.com/products");
        Thread.sleep(10000);
        WebElement acconsentButton = driver.findElement(By.xpath("html/body/div/div[2]/div[2]/div[2]/div[2]/button[1]/p"));
        acconsentButton.click();
        WebElement firstProductAddToCart = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("(//a[contains(@class, 'add-to-cart')])[1]")));
        firstProductAddToCart.click();
        WebElement viewCartLink = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//u[text()='View Cart']")));
        viewCartLink.click();
        WebElement proceedToCheckoutBtn = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//a[contains(text(), 'Proceed To Checkout')]")));
        proceedToCheckoutBtn.click();
        WebElement registerLoginModal = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//div[@class='modal-content']//u[text()='Register / Login']")));

        if (registerLoginModal.isDisplayed()) {
            System.out.println("✅ Risultato: Il sistema ha bloccato il checkout richiedendo il login. Comportamento corretto");
        } else {
            System.err.println("❌ Errore: Il popup di login non è comparso.");
        }

        assertTrue(registerLoginModal.isDisplayed());
    }
}
