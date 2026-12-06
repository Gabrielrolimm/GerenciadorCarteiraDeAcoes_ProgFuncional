(defproject gcamg "0.1.0-SNAPSHOT"
  :description "Gerenciador de carteira de ações"
  :url "https://github.com/"
  :license {:name "EPL-2.0 OR GPL-2.0-or-later WITH Classpath-exception-2.0"
            :url "https://www.eclipse.org/legal/epl-2.0/"}
  :dependencies [[org.clojure/clojure "1.12.2"]
                 [org.clojure/tools.cli "1.1.230"]
                 [clj-http "3.13.0"]
                 [cheshire "5.13.0"]
                 [compojure "1.7.1"]
                 [ring/ring-core "1.12.2"]
                 [ring/ring-jetty-adapter "1.12.2"]
                 [ring/ring-defaults "0.3.2"]
                 [ring/ring-json "0.5.1"]]
  :main ^:skip-aot gcamg.principal
  :plugins [[lein-ring "0.12.6"]]
  :ring {:handler gcamg.core/app}
  :target-path "target/%s"
  :profiles {:uberjar {:aot :all
                       :jvm-opts ["-Dclojure.compiler.direct-linking=true"]}})
