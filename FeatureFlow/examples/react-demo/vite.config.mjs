import {fileURLToPath} from "node:url";
const modules=fileURLToPath(new URL("../../frontend/node_modules/",import.meta.url));
export default {resolve:{alias:{"react-dom":modules+"react-dom",react:modules+"react"}},server:{host:"127.0.0.1",port:5174,strictPort:true,fs:{allow:[".",modules]},proxy:{"/demo":{target:"http://127.0.0.1:8090",rewrite:path=>path.slice(5)}}}};
