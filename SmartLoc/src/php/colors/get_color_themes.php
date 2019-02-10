<?php

require __DIR__ . '/colors_make.php';

//==============================================================================
$data = getColorThemes();
sendCleanBuffer($data);
