package de.elbtalgenuss.giftcard;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Controller
public class GiftcardController {

	private final GiftcardService giftcardService;

	public GiftcardController(GiftcardService giftcardService) {
		this.giftcardService = giftcardService;
	}

	@GetMapping("/giftcards")
	@PreAuthorize("hasRole('TENANT')")
	public String showGiftCardForm() {
		return "buy_giftcard";
	}

	@PostMapping("/giftcards")
	@PreAuthorize("hasRole('TENANT')")
	public String purchaseGiftCard(@RequestParam("balance") double balance, Model model) {
		try {
			Giftcard giftCard = giftcardService.createGiftcard(balance);
			model.addAttribute(	"code", giftCard.getCode());
			model.addAttribute("balance", giftCard.getBalance());
			return "giftcard";
		} catch (IllegalArgumentException e) {
			model.addAttribute("error", e.getMessage());
			return "buy_giftcard";
		}
	}

	@PostMapping("/giftcards/checkBalance")
	@PreAuthorize("hasRole('TENANT')")
	public String checkGiftCardBalance(@RequestParam("code") String code, Model model) {
		try {
			Giftcard giftCard = giftcardService.getGiftcardByCode(code)
				.orElseThrow(() -> new IllegalArgumentException("Invalid Gift Card Code."));
			model.addAttribute("checkSuccess", true);
			model.addAttribute("checkBalance", giftCard.getBalance());
		} catch (IllegalArgumentException e) {
			model.addAttribute("checkError", e.getMessage());
		}
		return "buy_giftcard";
	}

	@GetMapping("/giftcards/manage")
	@PreAuthorize("hasRole('ADMIN')")
	public String showRedeemForm() {
		return "manage_giftcard";
	}

	@PostMapping("/giftcards/redeem")
	@PreAuthorize("hasRole('ADMIN')")
	public String redeemGiftCard(@RequestParam("code") String code,
								 @RequestParam("totalPrice") double totalPrice,
								 Model model) {
		try {
			double remainingPrice = giftcardService.redeemGiftcard(code, totalPrice);
			Optional<Giftcard> giftCard = giftcardService.getGiftcardByCode(code);
			double remainingBalance = giftCard.map(Giftcard::getBalance).orElse(0.0);

			model.addAttribute("success", "Gift Card applied successfully!");
			model.addAttribute("appliedGiftCardAmount", totalPrice - remainingPrice);
			model.addAttribute("newPrice", remainingPrice);
			model.addAttribute("remainingBalance", remainingBalance);
		} catch (IllegalArgumentException e) {
			model.addAttribute("error", e.getMessage());
		}
		return "manage_giftcard";
	}

	@PostMapping("/giftcards/addBalance")
	@PreAuthorize("hasRole('ADMIN')")
	public String addGiftCardBalance(@RequestParam("code") String code,
									 @RequestParam("amount") double amount,
									 Model model) {
		try {
			Giftcard giftCard = giftcardService.addBalance(code, amount)
				.orElseThrow(() -> new IllegalArgumentException("Gift Card not found"));
			model.addAttribute("success", "Balance added successfully!");
			model.addAttribute("updatedBalance", giftCard.getBalance());
		} catch (IllegalArgumentException e) {
			model.addAttribute("error", e.getMessage());
		}
		return "manage_giftcard";
	}

	@GetMapping("/giftcards/list")
	@PreAuthorize("hasRole('ADMIN')")
	public String listAllGiftcards(Model model) {
		model.addAttribute("giftcards", giftcardService.getAllGiftcards());
		return "list_giftcards";
	}

	@PostMapping("/giftcards/checkValue")
	@PreAuthorize("hasRole('TENANT')")
	@ResponseBody
	public Map<String, Object> checkGiftCardValue(@RequestParam("code") String code) {
		Map<String, Object> response = new HashMap<>();
		try {
			Giftcard giftCard = giftcardService.getGiftcardByCode(code)
					.orElseThrow(() -> new IllegalArgumentException("Invalid Gift Card Code."));
			response.put("success", true);
			response.put("balance", giftCard.getBalance());
		} catch (IllegalArgumentException e) {
			response.put("success", false);
			response.put("error", e.getMessage());
		}
		return response;
	}
}
