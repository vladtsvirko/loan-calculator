package by.xy.calc.controller

import org.springframework.stereotype.Controller
import org.springframework.web.bind.annotation.RequestMapping

@Controller
class IndexController {

    @RequestMapping(value = ["/", "/{path:[^\\.]*}"])
    fun forward(): String {
        return "forward:/index.html"
    }
}
