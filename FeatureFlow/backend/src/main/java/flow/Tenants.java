package flow;

import java.util.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.*;

@RestController
@RequestMapping({"/api","/api/v1"})
@Transactional
class Tenants {
    final JdbcTemplate db;
    Tenants(JdbcTemplate db){this.db=db;}

    record Name(@NotBlank @Size(max=100) String name){}
    enum Role {ADMIN,DEVELOPER,RELEASE_MANAGER,VIEWER}
    record Invite(@NotNull UUID account,@NotNull Role role){}

    static UUID user(Jwt jwt){return UUID.fromString(jwt.getSubject());}

    void require(Jwt jwt, UUID org, String... roles){
        var granted=db.queryForList("select role from memberships where account_id=? and organization_id=? for share",
            String.class,user(jwt),org);
        if(granted.isEmpty()) throw new ResponseStatusException(NOT_FOUND);
        if(!Arrays.asList(roles).contains(granted.getFirst())) throw new ResponseStatusException(FORBIDDEN);
    }

    @GetMapping("/workspace")
    Map<String,Object> workspace(@AuthenticationPrincipal Jwt jwt){
        return Map.of("account",user(jwt),"email",db.queryForObject("select email from accounts where id=?",String.class,user(jwt)),"organizations",db.queryForList("""
            select o.id,o.name,m.role,p.id project_id,p.name project,e.id environment_id,e.name environment
            from memberships m join organizations o on o.id=m.organization_id
            left join projects p on p.organization_id=o.id and not p.archived
            left join environments e on e.project_id=p.id
            where m.account_id=? order by o.name,p.name,e.name
            """,user(jwt)),"invitations",db.queryForList("""
            select o.id,o.name,i.role from invitations i join organizations o on i.organization_id=o.id
            where i.account_id=? and expires_at>now()
            """,user(jwt)));
    }

    @PostMapping("/organizations")
    Map<String,UUID> create(@AuthenticationPrincipal Jwt jwt,@Valid @RequestBody Name body){
        var id=UUID.randomUUID();
        db.update("insert into organizations values(?,?)",id,body.name.strip());
        db.update("insert into memberships values(?,?,'OWNER')",id,user(jwt));
        return Map.of("id",id);
    }

    @PostMapping("/organizations/{org}/projects")
    Map<String,UUID> project(@AuthenticationPrincipal Jwt jwt,@PathVariable UUID org,@Valid @RequestBody Name body){
        require(jwt,org,"OWNER","ADMIN");
        var id=UUID.randomUUID();
        db.update("insert into projects(id,organization_id,name) values(?,?,?)",id,org,body.name.strip());
        for(String name:List.of("Development","Staging","Production"))
            db.update("insert into environments values(?,?,?,?)",UUID.randomUUID(),id,name,name.equals("Production"));
        return Map.of("id",id);
    }

    @DeleteMapping("/organizations/{org}/projects/{project}")
    void archive(@AuthenticationPrincipal Jwt jwt,@PathVariable UUID org,@PathVariable UUID project){
        require(jwt,org,"OWNER","ADMIN");
        if(db.update("update projects set archived=true where organization_id=? and id=?",org,project)==0)
            throw new ResponseStatusException(NOT_FOUND);
    }

    @PostMapping("/organizations/{org}/invite")
    void invite(@AuthenticationPrincipal Jwt jwt,@PathVariable UUID org,@Valid @RequestBody Invite body){
        require(jwt,org,"OWNER");
        if(db.update("""
            insert into invitations select ?,id,?,now()+interval '7 days' from accounts where id=?
            on conflict(organization_id,account_id) do update set role=excluded.role,expires_at=excluded.expires_at
            """,org,body.role.name(),body.account)==0)throw new ResponseStatusException(NOT_FOUND);
    }

    @PostMapping("/organizations/{org}/accept")
    void accept(@AuthenticationPrincipal Jwt jwt,@PathVariable UUID org){
        if(db.update("""
            with pending as (delete from invitations where account_id=? and organization_id=? and expires_at>now() returning *)
            insert into memberships select organization_id,account_id,role from pending on conflict do nothing
            """,user(jwt),org)==0)throw new ResponseStatusException(NOT_FOUND);
    }

    @GetMapping("/organizations/{org}/members")
    List<Map<String,Object>> members(@AuthenticationPrincipal Jwt jwt,@PathVariable UUID org){
        require(jwt,org,"OWNER");
        return db.queryForList("select account_id,role from memberships where organization_id=? order by account_id",org);
    }
    @PutMapping("/organizations/{org}/members")
    void role(@AuthenticationPrincipal Jwt jwt,@PathVariable UUID org,@Valid @RequestBody Invite body){
        require(jwt,org,"OWNER");
        if(db.update("update memberships set role=? where organization_id=? and account_id=? and role<>'OWNER'",
            body.role.name(),org,body.account)==0)throw new ResponseStatusException(NOT_FOUND);
    }
}
