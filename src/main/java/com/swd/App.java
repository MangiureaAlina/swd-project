package com.swd;

import io.javalin.Javalin;
import org.apache.commons.lang3.StringUtils;

public class App {
    private static final AccountService ACCOUNT = new AccountService("owner@example.com", 1_000);

    public static void main(String[] args) {
        Javalin.create()
                .get("/", ctx -> ctx.html(renderDashboard()))
                .post("/deposit", ctx -> processTransaction(ctx, true))
                .post("/withdraw", ctx -> processTransaction(ctx, false))
                .start(8080);
    }

    private static void processTransaction(io.javalin.http.Context ctx, boolean deposit) {
        String amountValue = ctx.formParam("amount");
        if (!StringUtils.isNumeric(amountValue)) {
            ctx.status(400).result("Amount must be a positive whole number.");
            return;
        }

        try {
            int amount = Integer.parseInt(amountValue);
            if (deposit) {
                ACCOUNT.deposit(amount);
            } else {
                ACCOUNT.withdraw(amount);
            }
        } catch (IllegalArgumentException | ArithmeticException exception) {
            ctx.status(400).result(exception.getMessage());
            return;
        }

        ctx.redirect("/");
    }

    private static String renderDashboard() {
        return """
                <!DOCTYPE html>
                <html lang="en">
                <head>
                    <meta charset="UTF-8">
                    <meta name="viewport" content="width=device-width, initial-scale=1">
                    <title>Bank Account Dashboard</title>
                    <style>
                        body { font-family: system-ui, sans-serif; max-width: 720px; margin: 3rem auto; padding: 0 1rem; color: #172033; background: #f4f7fb; }
                        main { background: white; padding: 2rem; border-radius: 12px; box-shadow: 0 4px 18px #17203318; }
                        h1 { margin-top: 0; } .balance { font-size: 2rem; font-weight: 700; color: #146c43; }
                        .forms { display: grid; grid-template-columns: repeat(auto-fit, minmax(220px, 1fr)); gap: 1.5rem; margin-top: 2rem; }
                        form { display: grid; gap: .75rem; } input, button { font: inherit; padding: .65rem; }
                        button { border: 0; border-radius: 6px; background: #175cd3; color: white; cursor: pointer; }
                    </style>
                </head>
                <body>
                    <main>
                        <h1>Bank Account Dashboard</h1>
                        <p>Account owner: <strong>%s</strong></p>
                        <p>Current balance</p>
                        <p class="balance">$%d</p>
                        <p>Average transaction amount: $%.2f</p>
                        <div class="forms">
                            <form action="/deposit" method="post">
                                <h2>Deposit</h2>
                                <label for="deposit-amount">Amount</label>
                                <input id="deposit-amount" name="amount" type="number" min="1" step="1" required>
                                <button type="submit">Deposit funds</button>
                            </form>
                            <form action="/withdraw" method="post">
                                <h2>Withdraw</h2>
                                <label for="withdraw-amount">Amount</label>
                                <input id="withdraw-amount" name="amount" type="number" min="1" step="1" required>
                                <button type="submit">Withdraw funds</button>
                            </form>
                        </div>
                    </main>
                </body>
                </html>
                """.formatted(ACCOUNT.getOwnerEmail(), ACCOUNT.getBalance(),
                ACCOUNT.getAverageTransactionAmount());
    }
}
