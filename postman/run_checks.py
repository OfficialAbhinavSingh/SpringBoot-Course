#!/usr/bin/env python3
"""Lab 01 request checklist. Runs against an EMPTY database, in order (ids 1,2,... are then fixed).
Usage: checks.py run [base_url]   -> execute + assert, print PASS/FAIL
       checks.py postman <file>   -> write the same requests as a Postman collection
"""
import json, sys, urllib.request, urllib.error

BASE = "http://localhost:8080/api/v1"

def jb(o): return json.dumps(o)

# (name, method, path, body|None, expected_status, check(fn(json)->bool)|None, check_description)
R = []
def add(name, method, path, body, status, check=None, why=""):
    R.append((name, method, path, body, status, check, why))

ASHA = {"name": "Asha Rao", "email": "asha@example.com", "phoneNumber": "+919876543210",
        "bio": "Backend dev", "githubUrl": "https://github.com/asha", "linkedInUrl": "https://linkedin.com/in/asha",
        "yearsOfExperience": 3, "skills": ["Java", "Spring Boot"]}
RAVI = {"name": "Ravi Kumar", "email": "ravi@example.com", "phoneNumber": "+919876500001",
        "bio": "Frontend dev", "yearsOfExperience": 2, "skills": ["React"]}
NOENT = ("members", "projectsOwned", "projectsEnrolled", "owner", "techStack")

def no_entity_leak(j):
    items = j if isinstance(j, list) else [j]
    return all(k not in it for it in items for k in NOENT) if all(isinstance(i, dict) for i in items) else True

# ---- Developer module
add("Dev: create Asha", "POST", "/developers", ASHA, 201,
    lambda j: j["id"] == 1 and j["skills"] == ["Java", "Spring Boot"] and "createdAt" in j, "201, id 1, skills as names")
add("Dev: create Ravi", "POST", "/developers", RAVI, 201, lambda j: j["id"] == 2)
add("Dev: duplicate email on create", "POST", "/developers", dict(ASHA, phoneNumber="+919876511111"), 409, None, "409 conflict")
add("Dev: list (page 0, defaults)", "GET", "/developers", None, 200,
    lambda j: j["totalElements"] == 2 and len(j["content"]) == 2 and j["page"] == 0 and j["size"] == 20
    and j["first"] and j["last"] and not j["empty"] and no_entity_leak(j["content"]), "page wrapper, 2 developers, no entity fields")
add("Dev: list page 1, size 1, sort email desc", "GET", "/developers?page=1&size=1&sortBy=email&order=desc", None, 200,
    lambda j: [d["id"] for d in j["content"]] == [1] and j["totalPages"] == 2 and j["last"] and not j["first"],
    "second page holds Asha (ravi@ sorts first when desc)")
add("Dev: list page past the end", "GET", "/developers?page=5", None, 200,
    lambda j: j["empty"] and j["content"] == [] and j["totalElements"] == 2, "200 with empty page")
add("Dev: list size 0 rejected", "GET", "/developers?size=0", None, 400, None, "400 bad size")
add("Dev: list unknown sortBy rejected", "GET", "/developers?sortBy=password", None, 400, None, "400, columns not probeable")
add("Dev: list bad order rejected", "GET", "/developers?order=sideways", None, 400)
add("Dev: non-numeric id", "GET", "/developers/abc", None, 400, None, "400, no internals leaked")
add("Dev: get by id", "GET", "/developers/1", None, 200, lambda j: j["email"] == "asha@example.com")
add("Dev: unknown id", "GET", "/developers/999", None, 404, None, "404 for unknown id")
add("Dev: search skill (match, case-insensitive)", "GET", "/developers/search?skill=java", None, 200,
    lambda j: [d["id"] for d in j] == [1], "only Asha")
add("Dev: search skill (no match)", "GET", "/developers/search?skill=cobol", None, 404, None, "404 when nothing matches")
add("Dev: PUT full update", "PUT", "/developers/2",
    {"name": "Ravi K", "email": "ravi@example.com", "phoneNumber": "+919876500001", "bio": "Full-stack dev",
     "yearsOfExperience": 4, "skills": ["Python"]}, 200,
    lambda j: j["name"] == "Ravi K" and j["bio"] == "Full-stack dev" and j["skills"] == ["Python"]
    and j.get("githubUrl") is None and j["id"] == 2, "all fields replaced, omitted githubUrl cleared, skills replaced")
add("Dev: PUT with another developer's email", "PUT", "/developers/2",
    {"name": "Ravi K", "email": "asha@example.com", "phoneNumber": "+919876500001", "bio": "x",
     "yearsOfExperience": 4}, 409, None, "409 on update conflict")
add("Dev: PUT unknown id", "PUT", "/developers/999",
    {"name": "Nobody", "email": "n@example.com", "phoneNumber": "+919876500009", "bio": "x",
     "yearsOfExperience": 1}, 404)
add("Dev: PATCH only bio", "PATCH", "/developers/1", {"bio": "Senior backend dev"}, 200,
    lambda j: j["bio"] == "Senior backend dev" and j["name"] == "Asha Rao" and j["email"] == "asha@example.com"
    and j["skills"] == ["Java", "Spring Boot"] and j["yearsOfExperience"] == 3, "untouched fields unchanged")
add("Dev: PATCH explicit null name + new years", "PATCH", "/developers/1", {"name": None, "yearsOfExperience": 7}, 200,
    lambda j: j["name"] == "Asha Rao" and j["yearsOfExperience"] == 7, "explicit null = unchanged")
add("Dev: PATCH skills replace", "PATCH", "/developers/1", {"skills": ["Java", "Docker"]}, 200,
    lambda j: j["skills"] == ["Docker", "Java"] and j["bio"] == "Senior backend dev")
add("Dev: PATCH another developer's phone", "PATCH", "/developers/1", {"phoneNumber": "+919876500001"}, 409)
add("Dev: PATCH unknown id", "PATCH", "/developers/999", {"bio": "x"}, 404)
add("Dev: GET after updates (persisted)", "GET", "/developers/1", None, 200,
    lambda j: j["bio"] == "Senior backend dev" and j["yearsOfExperience"] == 7 and j["name"] == "Asha Rao")

# ---- Project module
P1 = {"projectTitle": "Hackathon Matcher", "description": "Find teammates by skill", "ownerId": 1,
      "githubUrl": "https://github.com/asha/matcher", "skills": ["Java", "PostgreSQL"]}
add("Proj: create", "POST", "/projects", P1, 201,
    lambda j: j["projectId"] == 1 and j["memberCount"] == 1 and sorted(j["skills"]) == ["Java", "PostgreSQL"]
    and no_entity_leak(j), "201, owner auto-added as member, skills as names")
add("Proj: duplicate title for same owner", "POST", "/projects", P1, 409)
add("Proj: unknown owner", "POST", "/projects", dict(P1, ownerId=999, projectTitle="Other"), 404)
add("Proj: create second (owner 2)", "POST", "/projects",
    {"projectTitle": "Py Tools", "description": "Scripts", "ownerId": 2, "skills": ["Python"]}, 201, lambda j: j["projectId"] == 2)
add("Proj: create third (owner 1)", "POST", "/projects",
    {"projectTitle": "Docs Site", "description": "Docs", "ownerId": 1, "skills": []}, 201, lambda j: j["projectId"] == 3)
add("Proj: list all", "GET", "/projects", None, 200, lambda j: len(j) == 3 and no_entity_leak(j))
add("Proj: get by id", "GET", "/projects/1", None, 200, lambda j: j["projectTitle"] == "Hackathon Matcher")
add("Proj: unknown id", "GET", "/projects/999", None, 404)
add("Proj: search skill (match)", "GET", "/projects/search?skill=JAVA", None, 200, lambda j: [p["projectId"] for p in j] == [1])
add("Proj: search skill (no match)", "GET", "/projects/search?skill=cobol", None, 404)
add("Proj: by developer 1 (owner)", "GET", "/projects/developers/1", None, 200,
    lambda j: sorted(p["projectId"] for p in j) == [1, 3], "owned projects, no duplicates")
add("Proj: by developer 999 (unknown)", "GET", "/projects/developers/999", None, 404)
add("Proj: PUT full update", "PUT", "/projects/1",
    {"projectTitle": "Hackathon Matcher v2", "description": "Rewrite", "skills": ["Java"]}, 200,
    lambda j: j["projectTitle"] == "Hackathon Matcher v2" and j["description"] == "Rewrite" and j["skills"] == ["Java"]
    and j.get("githubUrl") is None and j["ownerId"] == 1 and j["projectId"] == 1, "replaced; owner/id kept; github cleared")
add("Proj: PUT title clash with owner's other project", "PUT", "/projects/3",
    {"projectTitle": "hackathon matcher v2", "description": "x"}, 409, None, "409 on update conflict")
add("Proj: PUT unknown id", "PUT", "/projects/999", {"projectTitle": "Zz", "description": "x"}, 404)
add("Proj: PATCH only description", "PATCH", "/projects/1", {"description": "Patched"}, 200,
    lambda j: j["description"] == "Patched" and j["projectTitle"] == "Hackathon Matcher v2" and j["skills"] == ["Java"])
add("Proj: PATCH explicit null title", "PATCH", "/projects/1", {"projectTitle": None, "githubUrl": "https://github.com/asha/new"}, 200,
    lambda j: j["projectTitle"] == "Hackathon Matcher v2" and j["githubUrl"] == "https://github.com/asha/new")
add("Proj: PATCH title clash", "PATCH", "/projects/3", {"projectTitle": "Hackathon Matcher v2"}, 409)
add("Proj: PATCH unknown id", "PATCH", "/projects/999", {"description": "x"}, 404)


def call(method, path, body):
    data = jb(body).encode() if body is not None else None
    req = urllib.request.Request(BASE + path, data=data, method=method,
                                 headers={"Content-Type": "application/json"} if data else {})
    try:
        with urllib.request.urlopen(req) as r:
            return r.status, r.read().decode()
    except urllib.error.HTTPError as e:
        return e.code, e.read().decode()


def run(base=None):
    global BASE
    if base: BASE = base
    fails = 0
    for name, method, path, body, status, check, why in R:
        st, txt = call(method, path, body)
        try: j = json.loads(txt) if txt else None
        except Exception: j = None
        ok = st == status
        detail = ""
        if ok and check is not None:
            try: ok = bool(check(j)); detail = "" if ok else " body check failed: " + txt[:300]
            except Exception as e: ok = False; detail = f" check error {e!r}: {txt[:300]}"
        elif not ok: detail = f" got {st} body {txt[:200]}"
        print(("PASS " if ok else "FAIL ") + f"{method:6} {path:40} {status}  {name}{detail}")
        fails += not ok
    print(f"\n{len(R) - fails}/{len(R)} passed")
    return fails


def postman(out):
    items = []
    for name, method, path, body, status, check, why in R:
        it = {"name": name, "request": {"method": method, "header": [{"key": "Content-Type", "value": "application/json"}],
              "url": {"raw": "{{baseUrl}}" + path, "host": ["{{baseUrl}}"], "path": path.split("?")[0].strip("/").split("/")}},
              "event": [{"listen": "test", "script": {"type": "text/javascript", "exec":
                  [f"pm.test('status is {status}' + ({json.dumps(' - ' + why) if why else chr(39)*2}), function () {{ pm.response.to.have.status({status}); }});"]}}]}
        if "?" in path:
            it["request"]["url"]["query"] = [{"key": k, "value": v} for k, v in
                                              (kv.split("=") for kv in path.split("?")[1].split("&"))]
        if body is not None:
            it["request"]["body"] = {"mode": "raw", "raw": json.dumps(body, indent=2),
                                     "options": {"raw": {"language": "json"}}}
        items.append(it)
    col = {"info": {"name": "DevConnect Lab 01 (Group A)", "schema":
           "https://schema.getpostman.com/json/collection/v2.1.0/collection.json",
           "description": "Run on an EMPTY database, in order, with the Collection Runner. Ids 1,2,3 are then deterministic."},
           "variable": [{"key": "baseUrl", "value": "http://localhost:8080/api/v1"}], "item": items}
    open(out, "w").write(json.dumps(col, indent=2) + "\n")
    print("wrote", out, len(items), "requests")


if __name__ == "__main__":
    if sys.argv[1] == "run": sys.exit(1 if run(*sys.argv[2:3]) else 0)
    elif sys.argv[1] == "postman": postman(sys.argv[2])
