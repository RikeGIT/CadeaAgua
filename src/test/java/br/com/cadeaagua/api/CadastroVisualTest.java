package br.com.cadeaagua.api;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.Select;
import java.time.Duration;

class CadastroVisualTest {

    @Test
    void roboPreencheCadastroCompleto() throws InterruptedException {
        WebDriver driver = new ChromeDriver();

        // Dá ao robô uma "margem de tolerância" de 5 segundos para encontrar os elementos na tela
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5));

        try {
            // 1. ATENÇÃO: Ajuste o final da URL para o nome exato do seu arquivo HTML de cadastro
            driver.get("http://localhost:8080/cadastro.html");

            // Pausa de 2 segundos para dar tempo do JavaScript buscar os bairros na API
            Thread.sleep(2000);

            // 2. Preenchendo os dados usando os IDs exatos do seu HTML
            driver.findElement(By.id("nome")).sendKeys("Paulo");
            driver.findElement(By.id("sobrenome")).sendKeys("Gomes");
            driver.findElement(By.id("email")).sendKeys("paulogomes@gmail.com");
            driver.findElement(By.id("telefone")).sendKeys("83997856432");
            driver.findElement(By.id("senha")).sendKeys("paulogomes123");

            // 3. Selecionando o Bairro
            WebElement elementoBairro = driver.findElement(By.id("bairro"));
            Select selectBairro = new Select(elementoBairro);
            selectBairro.selectByIndex(1); // Seleciona o primeiro bairro real da lista

            // Pausa de 1,5 segundos para o JavaScript buscar as ruas desse bairro específico
            Thread.sleep(1500);

            // 4. Selecionando a Rua
            WebElement elementoRua = driver.findElement(By.id("rua"));
            Select selectRua = new Select(elementoRua);
            selectRua.selectByIndex(1); // Seleciona a primeira rua disponível

            // Pausa para dar tempo do CEP ser preenchido sozinho na tela (função preencherCep)
            Thread.sleep(1000);

            // 5. Clicando no botão de Salvar (usando a classe btn-submit do seu HTML)
            WebElement botaoSalvar = driver.findElement(By.className("btn-submit"));
            botaoSalvar.click();

            // Pausa de 4 segundos para você ver a mensagem de sucesso e o redirecionamento
            Thread.sleep(4000);

        } finally {
            // Fecha o navegador e encerra o teste

        }
    }
}