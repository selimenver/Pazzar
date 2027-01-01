var grid = document.getElementById("grid");
var box = document.getElementById("search");
var form = document.getElementById("upload");
var note = document.getElementById("message");

var user = null;
var allProducts = [];
var myCart = [];
var editing = null;

try {
    var saved = JSON.parse(localStorage.getItem("cart"));
    if (Array.isArray(saved)) {
        myCart = saved;
    }
} catch (problem) {
    console.log(problem);
}

function get(id) {
    return document.getElementById(id);
}

function write(id, words) {
    get(id).textContent = words;
}

function makeText(tag, words) {
    var thing = document.createElement(tag);
    thing.textContent = words;
    return thing;
}

function makeButton(words, action) {
    var b = makeText("button", words);
    b.type = "button";
    b.onclick = action;
    return b;
}

function isMine(item) {
    return user && item.owner && item.owner.id == user.id;
}

function findById(list, id) {
    for (var i = 0; i < list.length; i++) {
        if (list[i].id == id) {
            return list[i];
        }
    }
    return null;
}

function addToCart(item) {
    if (item.stock <= 0) {
        alert("This product is out of stock.");
        return;
    }

    if (isMine(item)) {
        alert("You cannot buy your own product.");
        return;
    }

    var line = findById(myCart, item.id);

    if (line == null) {
        myCart.push({ id: item.id, name: item.name, price: item.price, amount: 1 });
    } else if (line.amount < item.stock) {
        line.amount = line.amount + 1;
    } else {
        alert("No more of this product in stock.");
    }

    showCart();
}

function takeOut(id) {
    var keep = [];
    for (var i = 0; i < myCart.length; i++) {
        if (myCart[i].id != id) {
            keep.push(myCart[i]);
        }
    }
    myCart = keep;
    showCart();
}

function makeCartRow(line) {
    var row = makeText("p", line.name + " x " + line.amount + " ");
    row.appendChild(makeButton("Remove", function () {
        takeOut(line.id);
    }));
    return row;
}

function showCart() {
    write("items", "");

    var count = 0;
    var sum = 0;

    for (var i = 0; i < myCart.length; i++) {
        get("items").appendChild(makeCartRow(myCart[i]));
        count = count + myCart[i].amount;
        sum = sum + Number(myCart[i].price) * myCart[i].amount;
    }

    write("cart", "My Cart (" + count + ")");

    if (count == 0) {
        write("total", "Your cart is empty.");
    } else {
        write("total", "Total: " + sum.toFixed(2) + " $");
    }

    get("checkout").disabled = count == 0;

    try {
        localStorage.setItem("cart", JSON.stringify(myCart));
    } catch (problem) {
        console.log(problem);
    }
}

function checkCart() {
    var keep = [];

    for (var i = 0; i < myCart.length; i++) {
        var line = myCart[i];
        var item = findById(allProducts, line.id);

        if (item != null && item.stock > 0) {
            line.name = item.name;
            line.price = item.price;
            if (line.amount > item.stock) {
                line.amount = item.stock;
            }
            keep.push(line);
        }
    }

    myCart = keep;
    showCart();
}

function readOrder(res) {
    return res.text().then(function (words) {
        var data = {};

        try {
            data = JSON.parse(words);
        } catch (problem) {
            data.message = words;
        }

        if (!res.ok) {
            throw new Error(data.detail || data.message || data.error || "Checkout failed.");
        }

        return data;
    });
}

function orderDone(data) {
    myCart = [];
    showCart();
    alert("Order placed successfully!\nOrder ID: " + data.orderId + "\nTotal: " + Number(data.total).toFixed(2) + " $");
    startLoading();
}

function resetButton() {
    write("checkout", "Checkout");
    get("checkout").disabled = myCart.length == 0;
}

function checkoutCart() {
    if (!user) {
        alert("Please log in before checking out.");
        get("auth").scrollIntoView();
        return;
    }

    if (myCart.length == 0) {
        alert("Your cart is empty.");
        return;
    }

    var list = [];

    for (var i = 0; i < myCart.length; i++) {
        var item = findById(allProducts, myCart[i].id);

        if (item && isMine(item)) {
            alert("You cannot buy your own product: " + item.name);
            return;
        }

        list.push({ productId: myCart[i].id, quantity: myCart[i].amount });
    }

    get("checkout").disabled = true;
    write("checkout", "Processing...");

    sendJson("/api/orders/checkout", "POST", { items: list })
        .then(readOrder)
        .then(orderDone)
        .catch(function (problem) {
            console.log(problem);
            alert(problem.message);
        })
        .then(resetButton);
}

function updateAccount() {
    if (user) {
        write("accountStatus", "Logged in as " + user.username);
        get("logout").hidden = false;
        get("auth").hidden = true;
    } else {
        write("accountStatus", "Not logged in");
        get("logout").hidden = true;
        get("auth").hidden = false;
    }

    showProducts(allProducts);
}

function loadUser() {
    return fetch("/api/auth/me")
        .then(function (res) {
            if (res.status == 401 || res.status == 403) {
                user = null;
                updateAccount();
                return null;
            }
            if (!res.ok) {
                throw new Error("Could not check your account.");
            }
            return res.json();
        })
        .then(function (data) {
            if (data) {
                user = data;
                updateAccount();
            }
        });
}

function sendJson(address, way, thing) {
    return fetch(address, {
        method: way,
        credentials: "same-origin",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(thing)
    });
}

function logIn(e) {
    e.preventDefault();

    var info = {
        email: get("loginEmail").value.trim(),
        password: get("loginPassword").value
    };

    write("loginMessage", "Logging in...");

    sendJson("/api/auth/login", "POST", info)
        .then(function (res) {
            if (!res.ok) {
                throw new Error("Login failed. Check your email and password.");
            }
            return loadUser();
        })
        .then(function () {
            if (!user) {
                throw new Error("Login worked, but the account could not be loaded.");
            }
            write("loginMessage", "Welcome back!");
            get("loginForm").reset();
            startLoading();
        })
        .catch(function (problem) {
            write("loginMessage", problem.message);
        });
}

function signUp(e) {
    e.preventDefault();

    var info = {
        username: get("registerUsername").value.trim(),
        email: get("registerEmail").value.trim(),
        password: get("registerPassword").value
    };

    write("registerMessage", "Creating account...");

    sendJson("/api/auth/register", "POST", info)
        .then(function (res) {
            if (!res.ok) {
                return res.text().then(function (words) {
                    throw new Error(words || "Registration failed.");
                });
            }
            write("registerMessage", "Account created. You can log in now.");
            get("registerForm").reset();
        })
        .catch(function (problem) {
            write("registerMessage", problem.message);
        });
}

function logOut() {
    fetch("/logout", { method: "POST", credentials: "same-origin" })
        .then(function (res) {
            if (!res.ok) {
                throw new Error("Logout failed.");
            }
            user = null;
            stopEditing();
            updateAccount();
            startLoading();
        })
        .catch(function (problem) {
            console.log(problem);
            alert("Could not log out. Please try again.");
        });
}

function makeCard(item) {
    var card = document.createElement("div");
    card.className = "card";

    var info = "No description available.";
    if (item.description) {
        info = item.description;
    }

    var left = "Out of stock";
    if (item.stock > 0) {
        left = "In stock: " + item.stock;
    }

    var price = makeText("p", Number(item.price).toFixed(2) + " $");
    price.className = "cost";

    var add = makeButton("Add to cart", function () {
        addToCart(item);
    });
    add.disabled = !(item.stock > 0);

    card.appendChild(makeText("h3", item.name));
    card.appendChild(makeText("p", info));
    card.appendChild(price);
    card.appendChild(makeText("p", left));
    if (isMine(item)) {
        card.appendChild(makeButton("Edit", function () {
            startEditing(item);
        }));
        card.appendChild(makeButton("Delete", function () {
            deleteProduct(item);
        }));
    } else {
        card.appendChild(add);
    }

    return card;
}

function showProducts(list) {
    grid.textContent = "";

    if (list.length == 0) {
        grid.textContent = "No products found.";
        return;
    }

    for (var i = 0; i < list.length; i++) {
        grid.appendChild(makeCard(list[i]));
    }
}

function doSearch() {
    var typed = box.value.trim().toLowerCase();
    var found = [];

    for (var i = 0; i < allProducts.length; i++) {
        var name = allProducts[i].name.toLowerCase();
        var info = "";

        if (allProducts[i].description) {
            info = allProducts[i].description.toLowerCase();
        }

        if (name.indexOf(typed) != -1 || info.indexOf(typed) != -1) {
            found.push(allProducts[i]);
        }
    }

    showProducts(found);
}

function checkKey(e) {
    if (e.key == "Enter") {
        doSearch();
    }
}

function startLoading() {
    grid.textContent = "Loading products...";

    fetch("/api/products")
        .then(function (res) {
            if (!res.ok) {
                throw new Error("Failed to load products.");
            }
            return res.json();
        })
        .then(function (data) {
            allProducts = data;
            checkCart();
            doSearch();
        })
        .catch(function (problem) {
            console.log(problem);
            grid.textContent = "Could not load products. Please try again.";
        });
}

function startEditing(item) {
    editing = item.id;

    get("title").value = item.name;
    get("details").value = item.description || "";
    get("price").value = item.price;
    get("stock").value = item.stock;

    write("send", "Save changes");
    get("cancel").hidden = false;
    note.textContent = "";
    form.scrollIntoView();
}

function stopEditing() {
    editing = null;
    form.reset();
    write("send", "Publish product");
    get("cancel").hidden = true;
}

function deleteProduct(item) {
    if (!confirm("Delete " + item.name + "?")) {
        return;
    }

    fetch("/api/products/" + item.id, { method: "DELETE" })
        .then(function (res) {
            if (!res.ok) {
                throw new Error("Failed to delete product.");
            }
            if (editing == item.id) {
                stopEditing();
            }
            startLoading();
        })
        .catch(function (problem) {
            console.log(problem);
            alert("Could not delete the product. You may not own it.");
        });
}

function saveProduct(e) {
    e.preventDefault();

    if (!user) {
        note.textContent = "Please log in before publishing a product.";
        get("auth").scrollIntoView();
        return;
    }

    var thing = {
        name: get("title").value.trim(),
        description: get("details").value.trim(),
        price: Number(get("price").value),
        stock: Number(get("stock").value)
    };

    var address = "/api/products";
    var way = "POST";

    if (editing != null) {
        address = "/api/products/" + editing;
        way = "PUT";
    }

    note.textContent = "Saving...";

    sendJson(address, way, thing)
        .then(function (res) {
            if (!res.ok) {
                throw new Error("Could not save the product.");
            }
            note.textContent = "Your product was saved!";
            stopEditing();
            startLoading();
        })
        .catch(function (problem) {
            console.log(problem);
            note.textContent = problem.message;
        });
}

form.onsubmit = saveProduct;
get("loginForm").onsubmit = logIn;
get("registerForm").onsubmit = signUp;
get("logout").onclick = logOut;

get("cancel").onclick = function () {
    stopEditing();
    note.textContent = "";
};

get("cart").onclick = function () {
    get("basket").hidden = !get("basket").hidden;
};

get("checkout").onclick = checkoutCart;
get("go").onclick = doSearch;
box.onkeydown = checkKey;

showCart();

loadUser()
    .then(startLoading)
    .catch(function (problem) {
        console.log(problem);
        user = null;
        updateAccount();
        startLoading();
    });