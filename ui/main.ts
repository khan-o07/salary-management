import "zone.js";
import "@angular/compiler";
import { bootstrapApplication } from "@angular/platform-browser";
import { Login } from "./login";
import { Directory } from "./directory";
import "./style.css";

bootstrapApplication(location.pathname === "/login" ? Login : Directory);
