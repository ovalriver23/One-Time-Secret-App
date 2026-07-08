using System.Security.Cryptography;

var builder = WebApplication.CreateBuilder(args);

builder.Services.AddOpenApi();

var accessTokens = new Dictionary<string, string>();
var refreshTokens = new Dictionary<string, string>();
var loginAttempts = new Dictionary<string, LoginAttemptState>();

var app = builder.Build();

if (app.Environment.IsDevelopment())
{
    app.MapOpenApi();
}

app.MapGet("/health", () =>
{
    return Results.Ok(new
    {
        status = "ok",
        app = "SecretOnceApi"
    });
});

app.MapPost("/api/auth/login", (LoginRequest request) =>
{
    var username = request.Username.Trim().ToLowerInvariant();

    if (loginAttempts.TryGetValue(username, out var attemptState))
    {
        if (attemptState.LockedUntilUtc > DateTime.UtcNow)
        {
            return Results.StatusCode(StatusCodes.Status429TooManyRequests);
        }
    }

    if (username == "intern" && request.Password == "123456")
    {
        loginAttempts.Remove(username);

        var accessToken = "access_" + GenerateSecureToken();
        var refreshToken = "refresh_" + GenerateSecureToken();

        accessTokens[accessToken] = username;
        refreshTokens[refreshToken] = username;

        return Results.Ok(new LoginResponse
        {
            AccessToken = accessToken,
            RefreshToken = refreshToken,
            ExpiresIn = 900
        });
    }

    if (!loginAttempts.TryGetValue(username, out attemptState))
    {
        attemptState = new LoginAttemptState();
        loginAttempts[username] = attemptState;
    }

    attemptState.FailedCount++;

    if (attemptState.FailedCount >= 3)
    {
        attemptState.LockedUntilUtc = DateTime.UtcNow.AddMinutes(1);
        attemptState.FailedCount = 0;

        return Results.StatusCode(StatusCodes.Status429TooManyRequests);
    }

    return Results.Unauthorized();
});


app.MapGet("/api/me", (HttpRequest request) =>
{
    var authorizationHeader = request.Headers.Authorization.ToString();

    if (string.IsNullOrWhiteSpace(authorizationHeader) ||
        !authorizationHeader.StartsWith("Bearer "))
    {
        return Results.Unauthorized();
    }

    var accessToken = authorizationHeader["Bearer ".Length..];

    if (!accessTokens.TryGetValue(accessToken, out var username))
    {
        return Results.Unauthorized();
    }

    return Results.Ok(new MeResponse
    {
        Username = username,
        App = "SecretOnce",
        Message = "You are authenticated."
    });
});


app.MapPost("/api/auth/refresh", (RefreshRequest request) =>
{
    if (string.IsNullOrWhiteSpace(request.RefreshToken))
    {
        return Results.Unauthorized();
    }

    if (!refreshTokens.TryGetValue(request.RefreshToken, out var username))
    {
        return Results.Unauthorized();
    }

    var newAccessToken = "access_" + GenerateSecureToken();

    accessTokens[newAccessToken] = username;

    return Results.Ok(new RefreshResponse
    {
        AccessToken = newAccessToken,
        ExpiresIn = 900
    });
});



app.MapPost("/api/auth/logout", (LogoutRequest request) =>
{
    if (string.IsNullOrWhiteSpace(request.RefreshToken))
    {
        return Results.BadRequest(new
        {
            error = "refreshToken is required"
        });
    }

    if (!refreshTokens.TryGetValue(request.RefreshToken, out var username))
    {
        return Results.Ok(new
        {
            message = "Logged out"
        });
    }

    refreshTokens.Remove(request.RefreshToken);

    var userAccessTokens = accessTokens
        .Where(pair => pair.Value == username)
        .Select(pair => pair.Key)
        .ToList();

    foreach (var token in userAccessTokens)
    {
        accessTokens.Remove(token);
    }

    return Results.Ok(new
    {
        message = "Logged out"
    });
});


string GenerateSecureToken()
{
    return Convert.ToBase64String(RandomNumberGenerator.GetBytes(32))
        .Replace("+", "-")
        .Replace("/", "_")
        .Replace("=", "");
}

app.Run();

record LoginRequest(string Username, string Password);

class LoginResponse
{
    public string AccessToken { get; set; } = "";
    public string RefreshToken { get; set; } = "";
    public int ExpiresIn { get; set; }
}

class MeResponse
{
    public string Username { get; set; } = "";
    public string App { get; set; } = "";
    public string Message { get; set; } = "";
}

record RefreshRequest(string RefreshToken);

class RefreshResponse
{
    public string AccessToken { get; set; } = "";
    public int ExpiresIn { get; set; }
}

record LogoutRequest(string RefreshToken);

class LoginAttemptState
{
    public int FailedCount { get; set; }
    public DateTime LockedUntilUtc { get; set; } = DateTime.MinValue;
}