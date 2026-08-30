package ru.netology.web;

import com.codeborne.selenide.Condition;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.Keys;

import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$$;
import static com.codeborne.selenide.Selenide.open;

public class CardDeliveryTest {

    String deliveryDate = LocalDate.now()
            .plusDays(3)
            .format(DateTimeFormatter.ofPattern("dd.MM.yyyy"));

    @Test
    void shouldSubmitFormSuccessfully() {
        open("http://localhost:9999");

        $("[data-test-id='city'] input").setValue("Москва");

        $("[data-test-id='date'] input")
                .sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);

        $("[data-test-id='date'] input").setValue(deliveryDate);
        $("[data-test-id='name'] input").setValue("Лев Маханько");
        $("[data-test-id='phone'] input").setValue("+79999999999");
        $("[data-test-id='agreement']").click();
        $$("button")
                .findBy(Condition.text("Забронировать"))
                .click();

        $("[data-test-id='notification']")
                .shouldBe(Condition.visible, Duration.ofSeconds(15));

        $("[data-test-id='notification'] .notification__title")
                .shouldHave(Condition.text("Успешно!"));

        $("[data-test-id='notification'] .notification__content")
                .shouldHave(Condition.text("Встреча успешно забронирована на " + deliveryDate));
    }

    @Test
    void shouldShowErrorIfCityIsEmpty() {
        open("http://localhost:9999");

        $("[data-test-id='date'] input")
                .sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);

        $("[data-test-id='date'] input").setValue(deliveryDate);
        $("[data-test-id='name'] input").setValue("Лев Маханько");
        $("[data-test-id='phone'] input").setValue("+79999999999");
        $("[data-test-id='agreement']").click();

        $$("button")
                .findBy(Condition.text("Забронировать"))
                .click();

        $("[data-test-id='city'].input_invalid .input__sub")
                .shouldBe(Condition.visible)
                .shouldHave(Condition.text("Поле обязательно для заполнения"));
    }

    @Test
    void shouldShowErrorIfAgreementIsNotChecked() {
        open("http://localhost:9999");

        $("[data-test-id='city'] input").setValue("Москва");

        $("[data-test-id='date'] input")
                .sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);

        $("[data-test-id='date'] input").setValue(deliveryDate);
        $("[data-test-id='name'] input").setValue("Лев Маханько");
        $("[data-test-id='phone'] input").setValue("+79999999999");
        $$("button")
                .findBy(Condition.text("Забронировать"))
                .click();

        $("[data-test-id='agreement'].input_invalid")
                .shouldBe(Condition.visible);
    }

    @Test
    void shouldShowErrorIfPhoneIsInvalid() {
        open("http://localhost:9999");

        $("[data-test-id='city'] input").setValue("Москва");

        $("[data-test-id='date'] input")
                .sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        $("[data-test-id='date'] input").setValue(deliveryDate);

        $("[data-test-id='name'] input").setValue("Лев Маханько");
        $("[data-test-id='phone'] input").setValue("12345");
        $("[data-test-id='agreement']").click();

        $$("button")
                .findBy(Condition.text("Забронировать"))
                .click();

        $("[data-test-id='phone'].input_invalid .input__sub")
                .shouldBe(Condition.visible)
                .shouldHave(Condition.text("Телефон указан неверно. Должно быть 11 цифр, например, +79012345678."));
    }

    @Test
    void shouldShowErrorIfNameIsInvalid() {
        open("http://localhost:9999");

        $("[data-test-id='city'] input").setValue("Москва");

        $("[data-test-id='date'] input")
                .sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        $("[data-test-id='date'] input").setValue(deliveryDate);

        $("[data-test-id='name'] input").setValue("Lev Makhanko");
        $("[data-test-id='phone'] input").setValue("+79999999999");
        $("[data-test-id='agreement']").click();

        $$("button")
                .findBy(Condition.text("Забронировать"))
                .click();

        $("[data-test-id='name'].input_invalid .input__sub")
                .shouldBe(Condition.visible)
                .shouldHave(Condition.text("Имя и Фамилия указаные неверно. Допустимы только русские буквы, пробелы и дефисы."));
    }

    @Test
    void shouldShowErrorIfDateIsTooEarly() {
        open("http://localhost:9999");

        $("[data-test-id='city'] input").setValue("Москва");

        String invalidDate = LocalDate.now()
                .plusDays(2)
                .format(DateTimeFormatter.ofPattern("dd.MM.yyyy"));

        $("[data-test-id='date'] input")
                .sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        $("[data-test-id='date'] input").setValue(invalidDate);

        $("[data-test-id='name'] input").setValue("Лев Маханько");
        $("[data-test-id='phone'] input").setValue("+79999999999");
        $("[data-test-id='agreement']").click();

        $$("button")
                .findBy(Condition.text("Забронировать"))
                .click();

        $("[data-test-id='date'] .input__sub")
                .shouldBe(Condition.visible)
                .shouldHave(Condition.text("Заказ на выбранную дату невозможен"));
    }
}

