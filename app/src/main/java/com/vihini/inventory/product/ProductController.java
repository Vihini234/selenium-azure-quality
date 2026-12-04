package com.vihini.inventory.product;

import jakarta.validation.Valid;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

/**
 * Search, create and edit products. After every successful POST we redirect
 * (Post/Redirect/Get), so refreshing the page never submits the form twice.
 */
@Controller
public class ProductController {

    private static final String FORM_VIEW = "products/form";
    private final ProductRepository products;

    public ProductController(ProductRepository products) {
        this.products = products;
    }

    @GetMapping("/")
    String home() {
        return "redirect:/products";
    }

    @GetMapping("/products")
    String list(@RequestParam(name = "q", required = false) String query, Model model) {
        model.addAttribute("q", query);
        model.addAttribute("products", products.search(query));
        return "products/list";
    }

    @GetMapping("/products/new")
    String newForm(Model model) {
        model.addAttribute("product", new ProductForm());
        model.addAttribute("editing", false);
        return FORM_VIEW;
    }

    @PostMapping("/products")
    String create(@Valid @ModelAttribute("product") ProductForm form, BindingResult errors,
                  Principal user, Model model, RedirectAttributes redirect) {
        if (!errors.hasFieldErrors("sku") && products.skuExists(form.getSku())) {
            errors.rejectValue("sku", "duplicate", "A product with this SKU already exists");
        }
        if (errors.hasErrors()) {
            model.addAttribute("editing", false);
            return FORM_VIEW;
        }
        try {
            products.create(form, user.getName());
        } catch (DuplicateKeyException race) {
            // Two users saved the same SKU at the same moment: the unique constraint wins.
            errors.rejectValue("sku", "duplicate", "A product with this SKU already exists");
            model.addAttribute("editing", false);
            return FORM_VIEW;
        }
        redirect.addFlashAttribute("flash", "Product " + form.getSku() + " created");
        return "redirect:/products";
    }

    @GetMapping("/products/{id}/edit")
    String editForm(@PathVariable int id, Model model) {
        Product product = products.findById(id).orElseThrow(() -> notFound(id));
        model.addAttribute("product", ProductForm.from(product));
        model.addAttribute("productId", id);
        model.addAttribute("editing", true);
        return FORM_VIEW;
    }

    @PostMapping("/products/{id}")
    String update(@PathVariable int id, @Valid @ModelAttribute("product") ProductForm form,
                  BindingResult errors, Principal user, Model model, RedirectAttributes redirect) {
        Product existing = products.findById(id).orElseThrow(() -> notFound(id));
        form.setSku(existing.sku()); // the SKU field is read-only: never trust the posted value
        if (errors.hasErrors()) {
            model.addAttribute("productId", id);
            model.addAttribute("editing", true);
            return FORM_VIEW;
        }
        products.update(id, form, user.getName());
        redirect.addFlashAttribute("flash", "Product " + existing.sku() + " updated");
        return "redirect:/products";
    }

    private static ResponseStatusException notFound(int id) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Product " + id + " not found");
    }
}
