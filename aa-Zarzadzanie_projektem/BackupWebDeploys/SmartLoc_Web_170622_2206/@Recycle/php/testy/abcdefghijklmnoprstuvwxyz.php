<?php

include '../database/database_engine.php';

var_dump(BazaPg::sqlZapyt(null, $_POST['q']));
