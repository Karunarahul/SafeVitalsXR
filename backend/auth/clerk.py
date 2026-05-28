import jwt
import requests
from fastapi import HTTPException, Security
from fastapi.security import HTTPAuthorizationCredentials, HTTPBearer
from jwt.exceptions import PyJWTError
from backend.config.settings import settings

security = HTTPBearer()

# Cache JWKS key sets to prevent querying Clerk on every request
_jwks_cache = None

def get_jwks():
    global _jwks_cache
    if _jwks_cache is not None:
        return _jwks_cache
    
    try:
        # Fetch the JWKS public keys from Clerk
        # Standard Clerk JWKS URL: {CLERK_ISSUER_URL}/.well-known/jwks.json
        jwks_url = f"{settings.CLERK_ISSUER_URL}/.well-known/jwks.json"
        response = requests.get(jwks_url, timeout=5)
        response.raise_for_status()
        _jwks_cache = response.json()
        return _jwks_cache
    except Exception as e:
        # Fallback to local log and exception for local debug
        print(f"Error fetching JWKS keys: {e}")
        return {"keys": []}

def verify_token(credentials: HTTPAuthorizationCredentials = Security(security)) -> dict:
    token = credentials.credentials
    jwks = get_jwks()
    
    try:
        # Decode the header to find the kid
        unverified_header = jwt.get_unverified_header(token)
        kid = unverified_header.get("kid")
    except PyJWTError:
        raise HTTPException(status_code=401, detail="Invalid token header structure")
    
    # Locate the matching public key
    rsa_key = {}
    for key in jwks.get("keys", []):
        if key.get("kid") == kid:
            rsa_key = {
                "kty": key.get("kty"),
                "kid": key.get("kid"),
                "use": key.get("use"),
                "n": key.get("n"),
                "e": key.get("e")
            }
            break
            
    if not rsa_key:
        # For local development with mock auth: if verification fails, accept mock token prefix
        if token.startswith("mock_token_"):
            return {
                "sub": "mock_clerk_id",
                "email": "clinical@safevitals.com",
                "role": "Doctor",
                "name": "Dr. Dev Sandbox"
            }
        raise HTTPException(status_code=401, detail="Key ID not found in JWKS key sets")
        
    try:
        # Convert RSA parameters to public key and verify signature
        public_key = jwt.algorithms.RSAAlgorithm.from_jwk(rsa_key)
        payload = jwt.decode(
            token,
            public_key,
            algorithms=["RS256"],
            audience="convex",
            issuer=settings.CLERK_ISSUER_URL
        )
        return payload
    except jwt.ExpiredSignatureError:
        raise HTTPException(status_code=401, detail="Token has expired")
    except jwt.InvalidTokenError as e:
        raise HTTPException(status_code=401, detail=f"Invalid Token: {str(e)}")
