package com.neusoft.nep.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PageController {

    @GetMapping("/")
    public String index() { return "index"; }

    // NEPS
    @GetMapping("/neps/login")    public String nepsLogin()    { return "neps/login"; }
    @GetMapping("/neps/register") public String nepsRegister() { return "neps/register"; }
    @GetMapping("/neps/index")    public String nepsIndex()    { return "neps/index"; }
    @GetMapping("/neps/history")  public String nepsHistory()  { return "neps/history"; }
    @GetMapping("/neps/grid")     public String nepsGrid()     { return "neps/grid"; }

    // NEPG
    @GetMapping("/nepg/login") public String nepgLogin() { return "nepg/login"; }
    @GetMapping("/nepg/index") public String nepgIndex() { return "nepg/index"; }

    // NEPM
    @GetMapping("/nepm/login") public String nepmLogin() { return "nepm/login"; }
    @GetMapping("/nepm/index") public String nepmIndex() { return "nepm/index"; }

    // NEPV
    @GetMapping("/nepv/index")     public String nepvIndex()     { return "nepv/index"; }
    @GetMapping("/nepv/dashboard") public String nepvDashboard() { return "nepv/dashboard"; }
    @GetMapping("/nepv/decision")  public String nepvDecision()  { return "nepv/decision"; }
}
