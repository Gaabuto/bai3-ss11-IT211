package com.example.bai3.test;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.ArrayList;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

public class ShoppingCartServiceTest {

    private ProductRepository productRepository;

    private CartRepository cartRepository;

    private ShoppingCartService shoppingCartService;

    @BeforeEach
    void setUp() {

        productRepository = mock(ProductRepository.class);

        cartRepository = mock(CartRepository.class);

        shoppingCartService =
                new ShoppingCartService(
                        productRepository,
                        cartRepository
                );
    }

    @Test
    void shouldAddProductToExistingCart() {

        Product product =
                new Product("P01", "Laptop", 1000, 10);

        ShoppingCart cart =
                new ShoppingCart("U01", new ArrayList<>());

        when(productRepository.findById("P01"))
                .thenReturn(Optional.of(product));

        when(cartRepository.findByUserId("U01"))
                .thenReturn(Optional.of(cart));

        shoppingCartService.addProductToCart(
                "U01",
                "P01",
                2
        );

        assertThat(cart.getItems()).hasSize(1);

        CartItem item = cart.getItems().get(0);

        assertThat(item.getQuantity()).isEqualTo(2);

        verify(cartRepository).save(cart);
    }

    @Test
    void shouldCreateCartWhenCartDoesNotExist() {

        Product product =
                new Product("P01", "Laptop", 1000, 10);

        when(productRepository.findById("P01"))
                .thenReturn(Optional.of(product));

        when(cartRepository.findByUserId("U01"))
                .thenReturn(Optional.empty());

        shoppingCartService.addProductToCart(
                "U01",
                "P01",
                1
        );

        ArgumentCaptor<ShoppingCart> captor =
                ArgumentCaptor.forClass(ShoppingCart.class);

        verify(cartRepository).save(captor.capture());

        ShoppingCart savedCart = captor.getValue();

        assertThat(savedCart.getItems()).hasSize(1);
    }

    @Test
    void shouldThrowExceptionWhenProductNotFound() {

        when(productRepository.findById("P99"))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() ->
                shoppingCartService.addProductToCart(
                        "U01",
                        "P99",
                        1
                )
        )
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Product not found");
    }

    @Test
    void shouldThrowExceptionWhenQuantityIsInvalid() {

        Product product =
                new Product("P01", "Laptop", 1000, 10);

        when(productRepository.findById("P01"))
                .thenReturn(Optional.of(product));

        assertThatThrownBy(() ->
                shoppingCartService.addProductToCart(
                        "U01",
                        "P01",
                        0
                )
        )
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Quantity must be greater than 0");
    }

    @Test
    void shouldThrowExceptionWhenStockIsNotEnough() {

        Product product =
                new Product("P01", "Laptop", 1000, 2);

        when(productRepository.findById("P01"))
                .thenReturn(Optional.of(product));

        assertThatThrownBy(() ->
                shoppingCartService.addProductToCart(
                        "U01",
                        "P01",
                        5
                )
        )
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Not enough stock");
    }

    @Test
    void shouldUpdateProductQuantitySuccessfully() {

        Product product =
                new Product("P01", "Laptop", 1000, 10);

        CartItem item =
                new CartItem("P01", 2, 1000);

        ShoppingCart cart =
                new ShoppingCart(
                        "U01",
                        new ArrayList<>()
                );

        cart.getItems().add(item);

        when(productRepository.findById("P01"))
                .thenReturn(Optional.of(product));

        when(cartRepository.findByUserId("U01"))
                .thenReturn(Optional.of(cart));

        shoppingCartService.updateProductQuantity(
                "U01",
                "P01",
                5
        );

        assertThat(item.getQuantity()).isEqualTo(5);

        verify(cartRepository).save(cart);
    }

    @Test
    void shouldThrowExceptionWhenUpdatedQuantityExceedsNewStock() {

        Product product =
                new Product("P01", "Laptop", 1000, 2);

        CartItem item =
                new CartItem("P01", 1, 1000);

        ShoppingCart cart =
                new ShoppingCart(
                        "U01",
                        new ArrayList<>()
                );

        cart.getItems().add(item);

        when(productRepository.findById("P01"))
                .thenReturn(Optional.of(product));

        when(cartRepository.findByUserId("U01"))
                .thenReturn(Optional.of(cart));

        assertThatThrownBy(() ->
                shoppingCartService.updateProductQuantity(
                        "U01",
                        "P01",
                        7
                )
        )
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Not enough stock");
    }

    @Test
    void shouldRemoveProductFromCartSuccessfully() {

        Product product =
                new Product("P01", "Laptop", 1000, 10);

        CartItem item =
                new CartItem("P01", 2, 1000);

        ShoppingCart cart =
                new ShoppingCart(
                        "U01",
                        new ArrayList<>()
                );

        cart.getItems().add(item);

        when(productRepository.findById("P01"))
                .thenReturn(Optional.of(product));

        when(cartRepository.findByUserId("U01"))
                .thenReturn(Optional.of(cart));

        shoppingCartService.removeProductFromCart(
                "U01",
                "P01"
        );

        assertThat(cart.getItems()).isEmpty();

        verify(cartRepository).save(cart);
    }

    @Test
    void shouldHandleRemovingDeletedProductGracefully() {

        CartItem item =
                new CartItem("P01", 2, 1000);

        ShoppingCart cart =
                new ShoppingCart(
                        "U01",
                        new ArrayList<>()
                );

        cart.getItems().add(item);

        when(productRepository.findById("P01"))
                .thenReturn(Optional.empty());

        when(cartRepository.findByUserId("U01"))
                .thenReturn(Optional.of(cart));

        shoppingCartService.removeProductFromCart(
                "U01",
                "P01"
        );

        assertThat(cart.getItems()).isEmpty();

        verify(cartRepository).save(cart);
    }

    @Test
    void shouldVerifyCorrectCartSavedAfterUpdate() {

        Product product =
                new Product("P01", "Laptop", 1000, 20);

        CartItem item =
                new CartItem("P01", 1, 1000);

        ShoppingCart cart =
                new ShoppingCart(
                        "U01",
                        new ArrayList<>()
                );

        cart.getItems().add(item);

        when(productRepository.findById("P01"))
                .thenReturn(Optional.of(product));

        when(cartRepository.findByUserId("U01"))
                .thenReturn(Optional.of(cart));

        shoppingCartService.updateProductQuantity(
                "U01",
                "P01",
                8
        );

        ArgumentCaptor<ShoppingCart> captor =
                ArgumentCaptor.forClass(ShoppingCart.class);

        verify(cartRepository).save(captor.capture());

        ShoppingCart savedCart =
                captor.getValue();

        assertThat(savedCart.getItems())
                .hasSize(1);

        assertThat(savedCart.getItems().get(0).getQuantity())
                .isEqualTo(8);
    }
}